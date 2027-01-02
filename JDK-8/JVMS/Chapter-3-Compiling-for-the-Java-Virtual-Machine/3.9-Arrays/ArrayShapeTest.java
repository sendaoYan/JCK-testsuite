/*
 * @test
 * @summary JVMS 3.9: the compiler emits newarray (with the proper atype code)
 *          for primitive arrays, anewarray with a CONSTANT_Class operand for
 *          reference arrays, and multianewarray with the array class and a
 *          dimensions operand for multi-dimensional arrays; arraylength reads
 *          an array's length.
 * @run main ArrayShapeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;

public class ArrayShapeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int[] newIntArray(int n) { return new int[n]; }
    static boolean[] newBoolArray(int n) { return new boolean[n]; }
    static String[] newRefArray(int n) { return new String[n]; }
    static int[][] new2D(int n, int m) { return new int[n][m]; }
    static int len(int[] a) { return a.length; }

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
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
        }
        String[] className = new String[n];
        for (int i = 1; i < n; i++) if (tag[i] == 7) className[i] = utf[classIdx[i]];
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
        return new Object[]{className, code};
    }

    static int u2(byte[] c, int i) { return ((c[i] & 0xff) << 8) | (c[i + 1] & 0xff); }

    static int indexOfOp(byte[] code, int op) {
        for (int i = 0; i < code.length; i++) if ((code[i] & 0xff) == op) return i;
        return -1;
    }

    public static void main(String[] args) throws Exception {
        check(newIntArray(3).length == 3 && newBoolArray(2).length == 2
                && newRefArray(1).length == 1 && new2D(2, 3)[1].length == 3
                && len(new int[5]) == 5, "array creation behaviour");

        byte[] b = readAll(ArrayShapeTest.class.getResourceAsStream("ArrayShapeTest.class"));
        Object[] p = parse(b);
        String[] className = (String[]) p[0];
        @SuppressWarnings("unchecked")
        java.util.Map<String, byte[]> code = (java.util.Map<String, byte[]>) p[1];

        byte[] ints = code.get("newIntArray");
        int ni = indexOfOp(ints, 0xBC);
        check(ni >= 0 && (ints[ni + 1] & 0xff) == 10, "int[] uses newarray T_INT (10)");

        byte[] bools = code.get("newBoolArray");
        int nb = indexOfOp(bools, 0xBC);
        check(nb >= 0 && (bools[nb + 1] & 0xff) == 4, "boolean[] uses newarray T_BOOLEAN (4)");

        byte[] refs = code.get("newRefArray");
        int na = indexOfOp(refs, 0xBD);
        check(na >= 0 && "java/lang/String".equals(className[u2(refs, na + 1)]),
                "String[] uses anewarray with CONSTANT_Class java/lang/String");

        byte[] multi = code.get("new2D");
        int nm = indexOfOp(multi, 0xC5);
        check(nm >= 0 && "[[I".equals(className[u2(multi, nm + 1)])
                && (multi[nm + 3] & 0xff) == 2,
                "int[][] uses multianewarray [[I dim 2");

        byte[] lc = code.get("len");
        check(indexOfOp(lc, 0xBE) >= 0, "a.length uses arraylength (0xBE)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
