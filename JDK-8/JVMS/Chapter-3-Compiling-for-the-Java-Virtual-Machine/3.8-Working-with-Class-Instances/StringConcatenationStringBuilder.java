/*
 * @test
 * @summary JLS 15.18.1 (Java SE 8): string concatenation converts each
 *          operand to a String (null becomes "null", primitives are widened)
 *          and appends the pieces in order; javac 8 desugars + with run-time
 *          operands into StringBuilder construction and append/toString calls
 *          (checked in the class file).
 * @run main StringConcatenationStringBuilder
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;

public class StringConcatenationStringBuilder {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route operands through method calls so the concatenation is performed at
    // run time instead of being constant-folded by javac.
    static int fi(int x) { return x; }
    static long fl(long x) { return x; }
    static double fd(double x) { return x; }
    static char fc(char c) { return c; }
    static boolean fb(boolean b) { return b; }
    static String fs(String s) { return s; }

    static String withObject(Object o) { return "value=" + o; }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static Object[] parse(byte[] b) throws Exception {
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        int[] tag = new int[n];
        String[] utf = new String[n];
        int[] classIdx = new int[n];
        int[] ntName = new int[n], ntDesc = new int[n];
        int[] refClass = new int[n], refNT = new int[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            tag[i] = t;
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                utf[i] = new String(s, "UTF-8");
            } else if (t == 7) classIdx[i] = d.readUnsignedShort();
            else if (t == 3 || t == 4) d.readInt();
            else if (t == 5 || t == 6) { d.readLong(); i++; }
            else if (t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
            else if (t == 12) { ntName[i] = d.readUnsignedShort(); ntDesc[i] = d.readUnsignedShort(); }
            else if (t == 9 || t == 10 || t == 11) { refClass[i] = d.readUnsignedShort(); refNT[i] = d.readUnsignedShort(); }
            else if (t == 17 || t == 18) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
        }
        String[] className = new String[n];
        String[] memberClass = new String[n], memberName = new String[n], memberDesc = new String[n];
        for (int i = 1; i < n; i++) {
            if (tag[i] == 7) className[i] = utf[classIdx[i]];
            if (tag[i] == 9 || tag[i] == 10 || tag[i] == 11) {
                memberClass[i] = utf[classIdx[refClass[i]]];
                memberName[i] = utf[ntName[refNT[i]]];
                memberDesc[i] = utf[ntDesc[refNT[i]]];
            }
        }
        d.readUnsignedShort(); d.readUnsignedShort(); d.readUnsignedShort();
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
            d.readUnsignedShort();
            int nameIdx = d.readUnsignedShort();
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            byte[] firstCode = null;
            for (int j = 0; j < ac; j++) {
                d.readUnsignedShort(); int len = d.readInt();
                byte[] attr = new byte[len]; d.readFully(attr);
                if (firstCode == null && len >= 8) {
                    int clen = ((attr[4] & 0xff) << 24) | ((attr[5] & 0xff) << 16)
                             | ((attr[6] & 0xff) << 8) | (attr[7] & 0xff);
                    if (clen > 0 && 8 + clen <= len) {
                        firstCode = new byte[clen];
                        System.arraycopy(attr, 8, firstCode, 0, clen);
                    }
                }
            }
            code.put(utf[nameIdx], firstCode);
        }
        return new Object[]{className, memberClass, memberName, memberDesc, code};
    }

    public static void main(String[] args) throws Exception {
        check("x1".equals("x" + fi(1)), "int operand appends its decimal form");
        check("xtrue".equals("x" + fb(true)), "boolean operand appends true/false");
        check("xc".equals("x" + fc('c')), "char operand appends the character");
        check("x1".equals("x" + fl(1L)), "long operand appends its decimal form");
        check("x1.5".equals("x" + fd(1.5)), "double operand appends its decimal form");
        check("12".equals(fs("1") + fs("2")), "string operands concatenate");
        check("value=null".equals(withObject(null)), "null operand becomes \"null\"");
        check("value=abc".equals(withObject("abc")), "object operand uses toString()");

        // The class file really desugars withObject into StringBuilder calls.
        byte[] b = readAll(StringConcatenationStringBuilder.class
                .getResourceAsStream("StringConcatenationStringBuilder.class"));
        Object[] p = parse(b);
        String[] className = (String[]) p[0], memberClass = (String[]) p[1];
        String[] memberName = (String[]) p[2], memberDesc = (String[]) p[3];
        @SuppressWarnings("unchecked")
        java.util.Map<String, byte[]> code = (java.util.Map<String, byte[]>) p[4];
        byte[] wc = code.get("withObject");
        check(wc != null && (wc[0] & 0xff) == 0xBB, "withObject starts with new");
        int newIdx = ((wc[1] & 0xff) << 8) | (wc[2] & 0xff);
        check("java/lang/StringBuilder".equals(className[newIdx]),
                "withObject allocates a StringBuilder");
        boolean init = false, appendObj = false, appendStr = false, toStr = false;
        for (int i = 0; i + 2 < wc.length; i++) {
            int op = wc[i] & 0xff;
            if (op == 0xB6 || op == 0xB7) {
                int idx = ((wc[i + 1] & 0xff) << 8) | (wc[i + 2] & 0xff);
                if (idx < memberClass.length
                        && "java/lang/StringBuilder".equals(memberClass[idx])) {
                    if (op == 0xB7 && "<init>".equals(memberName[idx])
                            && "()V".equals(memberDesc[idx])) init = true;
                    if (op == 0xB6 && "append".equals(memberName[idx])
                            && "(Ljava/lang/Object;)Ljava/lang/StringBuilder;"
                               .equals(memberDesc[idx])) appendObj = true;
                    if (op == 0xB6 && "append".equals(memberName[idx])
                            && "(Ljava/lang/String;)Ljava/lang/StringBuilder;"
                               .equals(memberDesc[idx])) appendStr = true;
                    if (op == 0xB6 && "toString".equals(memberName[idx])) toStr = true;
                }
            }
        }
        check(init, "withObject invokespecial StringBuilder.<init>()V");
        check(appendStr, "withObject appends the \"value=\" String constant");
        check(appendObj, "withObject appends the Object operand via append(Object)");
        check(toStr, "withObject calls StringBuilder.toString");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
