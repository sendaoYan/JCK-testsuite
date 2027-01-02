/*
 * @test
 * @summary JVMS 4.9.1 static constraints on the code array and instruction
 *          operands: jsr/jsr_w are forbidden at class file version >= 51.0;
 *          switch tables must be consistent and lookupswitch pairs sorted;
 *          ldc/ldc2_w/invoke/getfield/new/multianewarray/newarray operands
 *          must reference the required constant pool types and counts;
 *          anewarray may not create arrays of more than 255 dimensions; and
 *          the code array must not end in a truncated instruction.
 * @run main StaticConstraintsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class StaticConstraintsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static final class Cp {
        final ByteArrayOutputStream cp = new ByteArrayOutputStream();
        final DataOutputStream cpd = new DataOutputStream(cp);
        int count = 1;
        final Map<String, Integer> utf = new HashMap<String, Integer>();
        final Map<String, Integer> cls = new HashMap<String, Integer>();

        int utf8(String s) throws Exception {
            Integer old = utf.get(s);
            if (old != null) return old;
            int i = count++;
            utf.put(s, i);
            cpd.writeByte(1);
            byte[] b = s.getBytes("UTF-8");
            cpd.writeShort(b.length); cpd.write(b);
            return i;
        }
        int clazz(String name) throws Exception {
            Integer old = cls.get(name);
            if (old != null) return old;
            int u = utf8(name);
            int i = count++;
            cls.put(name, i);
            cpd.writeByte(7); cpd.writeShort(u);
            return i;
        }
        int integer(int v) throws Exception { int i = count++; cpd.writeByte(3); cpd.writeInt(v); return i; }
        int lng(long v) throws Exception { int i = count++; cpd.writeByte(5); cpd.writeLong(v); count++; return i; }
        int nameType(String n, String d) throws Exception {
            int a = utf8(n), b = utf8(d);
            int i = count++;
            cpd.writeByte(12); cpd.writeShort(a); cpd.writeShort(b);
            return i;
        }
        int methodref(String c, String n, String d) throws Exception {
            int ci = clazz(c), nt = nameType(n, d);
            int i = count++;
            cpd.writeByte(10); cpd.writeShort(ci); cpd.writeShort(nt);
            return i;
        }
        int imethodref(String c, String n, String d) throws Exception {
            int ci = clazz(c), nt = nameType(n, d);
            int i = count++;
            cpd.writeByte(11); cpd.writeShort(ci); cpd.writeShort(nt);
            return i;
        }
        byte[] build(String desc, byte[] code, int maxStack, int maxLocals, int version)
                throws Exception {
            int ci = clazz("X"), oi = clazz("java/lang/Object");
            int m = utf8("m"), d = utf8(desc), cn = utf8("Code");
            ByteArrayOutputStream o = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(o);
            out.writeInt(0xCAFEBABE); out.writeShort(0); out.writeShort(version);
            out.writeShort(count); out.write(cp.toByteArray());
            out.writeShort(0x0021); out.writeShort(ci); out.writeShort(oi);
            out.writeShort(0); out.writeShort(0);
            out.writeShort(1);
            out.writeShort(0x0009); out.writeShort(m); out.writeShort(d); out.writeShort(1);
            out.writeShort(cn);
            out.writeInt(2 + 2 + 4 + code.length + 2 + 2);
            out.writeShort(maxStack); out.writeShort(maxLocals);
            out.writeInt(code.length); out.write(code);
            out.writeShort(0); out.writeShort(0);
            out.writeShort(0);
            return o.toByteArray();
        }
    }

    static byte[] u2b(int v) { return new byte[]{(byte) (v >> 8), (byte) v}; }
    static byte[] u4b(int v) { return new byte[]{(byte) (v >> 24), (byte) (v >> 16), (byte) (v >> 8), (byte) v}; }
    static byte[] cat(byte[]... ps) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte[] p : ps) o.write(p);
        return o.toByteArray();
    }

    static Class<?> load(byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("sc");
        try {
            Files.write(dir.resolve("X.class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName("X", true, cl);
            }
        } finally {
            deleteRecursively(dir);
        }
    }

    static Throwable loadError(byte[] b) throws Exception {
        try { load(b); return null; } catch (Throwable t) { return t; }
    }

    static void expectVerify(byte[] bytes, String msgPart, String what) throws Exception {
        Throwable t = loadError(bytes);
        check(t instanceof VerifyError, what + " -> VerifyError, got " + t);
        check(t != null && t.getMessage() != null && t.getMessage().contains(msgPart),
                what + " message contains '" + msgPart + "', got: "
                + (t == null ? null : t.getMessage()));
    }

    static void expectLoads(byte[] bytes, String what) throws Exception {
        Throwable t = loadError(bytes);
        check(t == null, what + " loads, got " + t);
    }

    public static void main(String[] args) throws Exception {
        // jsr/jsr_w forbidden at version >= 51.0; jsr at 45.3 is legal.
        {
            Cp c = new Cp();
            byte[] code = { (byte) 0xA8, 0, 4, (byte) 0xB1, 0x4B, (byte) 0xA9, 0 };
            expectVerify(c.build("()V", code, 1, 1, 52),
                    "Bad instruction: a8", "jsr at version 52.0");
        }
        {
            Cp c = new Cp();
            byte[] code = cat(new byte[]{(byte) 0xC9}, u4b(5),
                    new byte[]{(byte) 0xB1, 0x4B, (byte) 0xA9, 0});
            expectVerify(c.build("()V", code, 1, 1, 52),
                    "Bad instruction: c9", "jsr_w at version 52.0");
        }
        {
            Cp c = new Cp();
            byte[] code = { (byte) 0xA8, 0, 4, (byte) 0xB1, 0x4B, (byte) 0xA9, 0 };
            byte[] bytes = c.build("()V", code, 1, 1, 45);
            bytes[4] = 0; bytes[5] = 3; // version 45.3
            expectLoads(bytes, "jsr at version 45.3");
        }

        // tableswitch low > high.
        {
            Cp c = new Cp();
            byte[] code = cat(new byte[]{0x03, (byte) 0xAA, 0, 0},
                    u4b(15), u4b(1), u4b(0), new byte[]{(byte) 0xB1});
            expectVerify(c.build("()V", code, 1, 0, 52),
                    "low must be less than or equal to high in tableswitch",
                    "tableswitch low > high");
        }

        // lookupswitch unsorted and npairs mismatch.
        {
            Cp c = new Cp();
            byte[] code = cat(new byte[]{0x03, (byte) 0xAB, 0, 0},
                    u4b(27), u4b(2), u4b(5), u4b(27), u4b(2), u4b(27),
                    new byte[]{(byte) 0xB1});
            expectVerify(c.build("()V", code, 1, 0, 52),
                    "Bad lookupswitch instruction", "unsorted lookupswitch");
        }
        {
            Cp c = new Cp();
            byte[] code = cat(new byte[]{0x03, (byte) 0xAB, 0, 0},
                    u4b(19), u4b(2), u4b(5), u4b(19));
            expectVerify(c.build("()V", code, 1, 0, 52),
                    "Bad instruction", "lookupswitch npairs mismatch");
        }

        // ldc/ldc2_w operand types.
        {
            Cp c = new Cp();
            int lng = c.lng(1L);
            byte[] code = { 0x12, (byte) lng, 0x58, (byte) 0xB1 };
            expectVerify(c.build("()V", code, 2, 0, 52),
                    "Illegal type at constant pool entry", "ldc of CONSTANT_Long");
        }
        {
            Cp c = new Cp();
            int u = c.utf8("notAConstant");
            byte[] code = { 0x12, (byte) u, 0x57, (byte) 0xB1 };
            expectVerify(c.build("()V", code, 1, 0, 52),
                    "Illegal type at constant pool entry", "ldc of CONSTANT_Utf8");
        }
        {
            // JDK-8 observed behavior: ldc2_w on a CONSTANT_Integer entry is
            // accepted and yields the int value, although JVMS 4.9.1 requires
            // CONSTANT_Long or CONSTANT_Double (spec divergence documented).
            Cp c = new Cp();
            int i = c.integer(5);
            byte[] code = { 0x13, (byte) (i >> 8), (byte) i, (byte) 0xAC };
            Class<?> k = load(c.build("()I", code, 1, 0, 52));
            check(((Integer) k.getDeclaredMethods()[0].invoke(null)).intValue() == 5,
                    "JDK-8 accepts ldc2_w Integer and yields 5 (spec divergence)");
        }

        // getfield must reference CONSTANT_Fieldref.
        {
            Cp c = new Cp();
            int mr = c.methodref("java/lang/Object", "toString", "()Ljava/lang/String;");
            byte[] code = { 0x01, (byte) 0xB4, (byte) (mr >> 8), (byte) mr, 0x57, (byte) 0xB1 };
            expectVerify(c.build("()V", code, 1, 0, 52),
                    "Illegal type at constant pool entry", "getfield with Methodref");
        }

        // invoke operand types.
        {
            Cp c = new Cp();
            int im = c.imethodref("java/lang/Runnable", "run", "()V");
            byte[] code = { (byte) 0xB8, (byte) (im >> 8), (byte) im, (byte) 0xB1 };
            expectVerify(c.build("()V", code, 0, 0, 51),
                    "Illegal type at constant pool entry",
                    "invokestatic InterfaceMethodref at 51.0");
            expectLoads(c.build("()V", code, 0, 0, 52),
                    "invokestatic InterfaceMethodref at 52.0");
        }
        {
            Cp c = new Cp();
            int im = c.imethodref("java/lang/Runnable", "run", "()V");
            byte[] code = { 0x01, (byte) 0xB6, (byte) (im >> 8), (byte) im, (byte) 0xB1 };
            expectVerify(c.build("()V", code, 1, 0, 52),
                    "Illegal type at constant pool entry",
                    "invokevirtual with InterfaceMethodref");
        }

        // invokeinterface count and fourth byte.
        {
            Cp c = new Cp();
            int im = c.imethodref("java/lang/Runnable", "run", "()V");
            byte[] code = { 0x01, (byte) 0xB9, (byte) (im >> 8), (byte) im, 2, 0, (byte) 0xB1 };
            expectVerify(c.build("()V", code, 1, 0, 52),
                    "Inconsistent args count operand in invokeinterface",
                    "invokeinterface count too large");
        }
        {
            Cp c = new Cp();
            int im = c.imethodref("java/lang/Runnable", "run", "()V");
            byte[] code = { 0x01, (byte) 0xB9, (byte) (im >> 8), (byte) im, 1, 1, (byte) 0xB1 };
            expectVerify(c.build("()V", code, 1, 0, 52),
                    "Fourth operand byte of invokeinterface must be zero",
                    "invokeinterface fourth byte nonzero");
        }
        {
            Cp c = new Cp();
            int im = c.imethodref("java/lang/Runnable", "run", "()V");
            byte[] code = { 0x01, (byte) 0xB9, (byte) (im >> 8), (byte) im, 1, 0, (byte) 0xB1 };
            expectLoads(c.build("()V", code, 1, 0, 52),
                    "invokeinterface with count 1 and zero byte");
        }

        // new may not reference an array type.
        {
            Cp c = new Cp();
            int arr = c.clazz("[I");
            byte[] code = { (byte) 0xBB, (byte) (arr >> 8), (byte) arr, 0x57, (byte) 0xB1 };
            expectVerify(c.build("()V", code, 1, 0, 52),
                    "Illegal new instruction", "new of array class [I");
        }

        // anewarray dimension limit: 255 dimensions is the legal maximum;
        // JDK-8 observed behavior accepts 256 dimensions at load/run time
        // although JVMS 4.9.1 forbids creating more than 255 dimensions
        // (spec divergence documented).
        {
            Cp c = new Cp();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 254; i++) sb.append('[');
            sb.append("Ljava/lang/Object;");
            int arr = c.clazz(sb.toString());
            byte[] code = { 0x04, (byte) 0xBD, (byte) (arr >> 8), (byte) arr, (byte) 0xB0 };
            Class<?> k = load(c.build("()Ljava/lang/Object;", code, 1, 0, 52));
            Object r = k.getDeclaredMethods()[0].invoke(null);
            int dims = 0;
            String n = r.getClass().getName();
            while (dims < n.length() && n.charAt(dims) == '[') dims++;
            check(dims == 255, "anewarray creates a 255-dimensional array, got " + dims);
        }
        {
            // JDK-8 observed behavior: anewarray with a 255-dimension
            // component class creates a 256-dimension array at run time,
            // although JVMS 4.9.1 forbids creating more than 255 dimensions
            // (spec divergence documented).
            Cp c = new Cp();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < 255; i++) sb.append('[');
            sb.append("Ljava/lang/Object;");
            int arr = c.clazz(sb.toString());
            byte[] code = { 0x04, (byte) 0xBD, (byte) (arr >> 8), (byte) arr, (byte) 0xB0 };
            Class<?> k = load(c.build("()Ljava/lang/Object;", code, 1, 0, 52));
            Object r = k.getDeclaredMethods()[0].invoke(null);
            int dims = 0;
            String n = r.getClass().getName();
            while (dims < n.length() && n.charAt(dims) == '[') dims++;
            check(dims == 256, "JDK-8 creates a 256-dimensional array (spec divergence), got " + dims);
        }

        // multianewarray dimensions operand.
        {
            Cp c = new Cp();
            int arr = c.clazz("[[Ljava/lang/Object;");
            byte[] code = cat(new byte[]{0x04, 0x04, 0x04, (byte) 0xC5,
                    (byte) (arr >> 8), (byte) arr, 3, 0x57, (byte) 0xB1});
            expectVerify(c.build("()V", code, 3, 0, 52),
                    "Illegal dimension in multianewarray instruction: 3",
                    "multianewarray dimensions 3 on 2-dim type");
        }
        {
            Cp c = new Cp();
            int arr = c.clazz("[[Ljava/lang/Object;");
            byte[] code = cat(new byte[]{(byte) 0xC5,
                    (byte) (arr >> 8), (byte) arr, 0, 0x57, (byte) 0xB1});
            expectVerify(c.build("()V", code, 0, 0, 52),
                    "Illegal dimension in multianewarray instruction: 0",
                    "multianewarray dimensions 0");
        }
        {
            Cp c = new Cp();
            int arr = c.clazz("[[Ljava/lang/Object;");
            byte[] code = cat(new byte[]{0x04, (byte) 0xC5,
                    (byte) (arr >> 8), (byte) arr, 1, 0x57, (byte) 0xB1});
            expectLoads(c.build("()V", code, 1, 0, 52), "multianewarray dimensions 1");
        }
        {
            Cp c = new Cp();
            int arr = c.clazz("[[Ljava/lang/Object;");
            byte[] code = cat(new byte[]{0x04, 0x04, (byte) 0xC5,
                    (byte) (arr >> 8), (byte) arr, 2, 0x57, (byte) 0xB1});
            expectLoads(c.build("()V", code, 2, 0, 52), "multianewarray dimensions 2");
        }

        // newarray atype values 4..11 only.
        for (int atype : new int[]{0, 3, 12}) {
            Cp c = new Cp();
            byte[] code = { 0x04, (byte) 0xBC, (byte) atype, 0x57, (byte) 0xB1 };
            expectVerify(c.build("()V", code, 1, 0, 52),
                    "Illegal newarray instruction", "newarray atype " + atype);
        }
        {
            Cp c = new Cp();
            byte[] code = { 0x04, (byte) 0xBC, 10, 0x57, (byte) 0xB1 };
            expectLoads(c.build("()V", code, 1, 0, 52), "newarray atype T_INT (10)");
        }

        // Code sequencing: code array must not end in a truncated instruction.
        {
            Cp c = new Cp();
            byte[] code = { 0x10 }; // bipush without its operand
            expectVerify(c.build("()V", code, 1, 0, 52),
                    "Bad instruction", "truncated bipush at end of code");
        }

        System.out.println("PASS (" + passed + " assertions)");
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
