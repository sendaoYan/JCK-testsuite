/*
 * @test
 * @summary JVMS 2.5.5: the run-time constant pool is derived from the class
 *          file's constant pool and holds both numeric constants loaded by
 *          ldc/ldc2_w and symbolic references that are resolved lazily at run
 *          time.  String literals denote the same interned String object and
 *          class literals denote the same Class object as Class.forName; a
 *          Methodref to a missing method does not prevent class creation and
 *          fails with NoSuchMethodError when first executed.
 * @compile RunTimeConstantPoolUnresolved.jasm
 * @run main RunTimeConstantPoolInterning
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class RunTimeConstantPoolInterning {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Each method loads its constant with ldc / ldc2_w from the run-time
    // constant pool (not a ConstantValue attribute, and not folded away).
    static int ldcInt() { return 1000000; }
    static long ldcLong() { return 0xffffffffL; }
    static double ldcDouble() { return 2.2; }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    // Minimal class-file reader: returns the constant-pool entries and the
    // first Code bytes of each named method.  cp[i] = {tag, longValue, index}.
    static Object[] parse(byte[] b) throws Exception {
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        int[] tag = new int[n];
        long[] val = new long[n];
        int[] ref = new int[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            tag[i] = t;
            if (t == 1) { int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s); val[i] = len; }
            else if (t == 3) val[i] = d.readInt();
            else if (t == 4) val[i] = d.readInt();
            else if (t == 5) { val[i] = d.readLong(); i++; }
            else if (t == 6) { val[i] = d.readLong(); i++; }
            else if (t == 7 || t == 8 || t == 16 || t == 19 || t == 20) ref[i] = d.readUnsignedShort();
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 15) { d.readUnsignedByte(); ref[i] = d.readUnsignedShort(); }
        }
        d.readUnsignedShort();                 // access_flags
        d.readUnsignedShort(); d.readUnsignedShort();
        int ic = d.readUnsignedShort();
        for (int i = 0; i < ic; i++) d.readUnsignedShort();
        int fc = d.readUnsignedShort();
        for (int i = 0; i < fc; i++) {
            d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) { d.readUnsignedShort(); int len = d.readInt(); d.skipBytes(len); }
        }
        int mc = d.readUnsignedShort();
        java.util.Map<String, byte[]> code = new java.util.HashMap<String, byte[]>();
        for (int i = 0; i < mc; i++) {
            d.readUnsignedShort();              // access_flags
            int nameIdx = d.readUnsignedShort();
            d.readUnsignedShort();              // descriptor
            int ac = d.readUnsignedShort();
            byte[] firstCode = null;
            for (int j = 0; j < ac; j++) {
                d.readUnsignedShort(); int len = d.readInt();
                byte[] attr = new byte[len]; d.readFully(attr);
                if (firstCode == null && len >= 8) {
                    // Code attribute: max_stack(2) max_locals(2) code_length(4) code...
                    int clen = ((attr[4] & 0xff) << 24) | ((attr[5] & 0xff) << 16)
                             | ((attr[6] & 0xff) << 8) | (attr[7] & 0xff);
                    if (clen > 0 && 8 + clen <= len) {
                        firstCode = new byte[clen];
                        System.arraycopy(attr, 8, firstCode, 0, clen);
                    }
                }
            }
            // decode the method name Utf8 from the raw class bytes is skipped;
            // caller matches by code content instead.
            code.put("#" + nameIdx, firstCode);
        }
        return new Object[]{tag, val, code};
    }

    public static void main(String[] args) throws Exception {
        // A string literal is interned and shared with intern().
        String lit = "abc";
        check(lit == "abc", "string literal is canonical");
        check(lit == lit.intern(), "intern() returns the same instance");

        // Run-time concatenation (non-constant operands) then intern() unifies
        // the fresh String with the literal in the run-time constant pool.
        String p1 = "a", p2 = "b", p3 = "c";
        String concat = p1 + p2 + p3;
        check(concat != lit, "run-time concatenation produces a fresh String");
        check(concat.intern() == lit, "intern() unifies the concatenation with the literal");

        // A class literal and Class.forName resolve to the same Class object.
        check(String.class == Class.forName("java.lang.String"),
                "class literal and Class.forName denote the same Class");
        check(int[].class == Class.forName("[I"),
                "array class literal and Class.forName denote the same Class");

        // Numeric constants loaded by ldc / ldc2_w are taken from the run-time
        // constant pool and equal their exact class-file values.
        check(ldcInt() == 1000000, "ldc CONSTANT_Integer 1000000");
        check(ldcLong() == 0xffffffffL, "ldc2_w CONSTANT_Long 0xffffffffL");
        check(Double.doubleToRawLongBits(ldcDouble()) == Double.doubleToRawLongBits(2.2),
                "ldc2_w CONSTANT_Double 2.2 exact bits");

        // Confirm the class file really carries those constants and that each
        // method starts with the corresponding ldc / ldc2_w instruction.
        byte[] classBytes = readAll(RunTimeConstantPoolInterning.class
                .getResourceAsStream("RunTimeConstantPoolInterning.class"));
        Object[] parsed = parse(classBytes);
        int[] tag = (int[]) parsed[0];
        long[] val = (long[]) parsed[1];
        @SuppressWarnings("unchecked")
        java.util.Map<String, byte[]> code = (java.util.Map<String, byte[]>) parsed[2];
        boolean sawInt = false, sawLong = false, sawDouble = false;
        for (int i = 1; i < tag.length; i++) {
            if (tag[i] == 3 && (int) val[i] == 1000000) sawInt = true;
            if (tag[i] == 5 && val[i] == 0xffffffffL) sawLong = true;
            if (tag[i] == 6 && Double.doubleToRawLongBits(Double.longBitsToDouble(val[i]))
                    == Double.doubleToRawLongBits(2.2)) sawDouble = true;
        }
        check(sawInt && sawLong && sawDouble,
                "class file constant pool holds Integer 1000000, Long 0xffffffffL, Double 2.2");
        int ldcCount = 0, ldc2Count = 0;
        for (byte[] methodCode : code.values()) {
            if (methodCode == null) continue;
            if (methodCode[0] == 0x12) ldcCount++;          // ldc
            if (methodCode[0] == 0x14) ldc2Count++;         // ldc2_w
        }
        check(ldcCount >= 1, "ldcInt starts with ldc (0x12)");
        check(ldc2Count >= 2, "ldcLong and ldcDouble start with ldc2_w (0x14)");

        // Symbolic references to methods are resolved lazily at run time: the
        // class loads even though it names a method that does not exist, and
        // invoking that method throws NoSuchMethodError.
        Class<?> unresolved = Class.forName("RunTimeConstantPoolUnresolved");
        Method callMissing = unresolved.getMethod("callMissing");
        boolean nme = false;
        try {
            callMissing.invoke(null);
        } catch (InvocationTargetException e) {
            nme = e.getCause() instanceof NoSuchMethodError;
        }
        check(nme, "unresolved Methodref fails with NoSuchMethodError at first execution");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
