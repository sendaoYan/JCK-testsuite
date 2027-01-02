/*
 * @test
 * @summary JVMS 3.6 (Java SE 8): instance method arguments are received in
 *          local variables 1..n (local 0 is this), while class (static) method
 *          arguments start at local 0; each double argument occupies two
 *          consecutive local slots, so doubleLocals(double,double) uses dload_1
 *          and dload_3.
 * @run main ArgSlotShapeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class ArgSlotShapeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    int addTwo(int i, int j) { return i + j; }
    static int addTwoStatic(int i, int j) { return i + j; }
    double doubleLocals(double d1, double d2) { return d1 + d2; }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static int u4(byte[] c, int i) {
        return ((c[i] & 0xff) << 24) | ((c[i + 1] & 0xff) << 16)
             | ((c[i + 2] & 0xff) << 8) | (c[i + 3] & 0xff);
    }

    static int insnLen(byte[] c, int pc) {
        int op = c[pc] & 0xff;
        switch (op) {
            case 0x10: case 0x12: case 0x15: case 0x16: case 0x17: case 0x18: case 0x19:
            case 0x36: case 0x37: case 0x38: case 0x39: case 0x3a: case 0xa9: case 0xbc:
                return 2;
            case 0x11: case 0x13: case 0x14: case 0x84:
            case 0x99: case 0x9a: case 0x9b: case 0x9c: case 0x9d: case 0x9e:
            case 0x9f: case 0xa0: case 0xa1: case 0xa2: case 0xa3: case 0xa4:
            case 0xa5: case 0xa6: case 0xa7: case 0xa8:
            case 0xb2: case 0xb3: case 0xb4: case 0xb5: case 0xb6: case 0xb7: case 0xb8:
            case 0xbb: case 0xbd: case 0xc0: case 0xc1: case 0xc6: case 0xc7:
                return 3;
            case 0xc5: return 4;
            case 0xb9: case 0xba: case 0xc8: case 0xc9: return 5;
            case 0xc4: return (c[pc + 1] & 0xff) == 0x84 ? 6 : 4;
            case 0xaa: {
                int base = (pc + 1 + 3) & ~3;
                int low = u4(c, base + 4), high = u4(c, base + 8);
                return base + 12 + (high - low + 1) * 4 - pc;
            }
            case 0xab: {
                int base = (pc + 1 + 3) & ~3;
                int npairs = u4(c, base + 4);
                return base + 8 + npairs * 8 - pc;
            }
            default: return 1;
        }
    }

    static byte[] methodCode(byte[] b, String target) throws Exception {
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        String[] utf = new String[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                utf[i] = new String(s, "UTF-8");
            } else if (t == 7 || t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
            else if (t == 3 || t == 4) d.readInt();
            else if (t == 5 || t == 6) { d.readLong(); i++; }
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) { d.readUnsignedShort(); d.readUnsignedShort(); }
            else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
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
        for (int i = 0; i < mc; i++) {
            d.readUnsignedShort();
            String name = utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            for (int j = 0; j < ac; j++) {
                d.readUnsignedShort(); int len = d.readInt();
                byte[] attr = new byte[len]; d.readFully(attr);
                if (target.equals(name) && len >= 8) {
                    int clen = u4(attr, 4);
                    if (clen > 0 && 8 + clen <= len) {
                        byte[] code = new byte[clen];
                        System.arraycopy(attr, 8, code, 0, clen);
                        return code;
                    }
                }
            }
        }
        return null;
    }

    static void checkOps(byte[] b, String name, int[] expected) throws Exception {
        byte[] code = methodCode(b, name);
        check(code != null, name + " has Code");
        List<Integer> ops = new ArrayList<Integer>();
        for (int pc = 0; pc < code.length; pc += insnLen(code, pc))
            ops.add(code[pc] & 0xff);
        check(ops.size() == expected.length,
                name + " has " + expected.length + " instructions, got " + ops.size());
        for (int i = 0; i < expected.length; i++)
            check(ops.get(i) == expected[i],
                    name + " instruction " + i + " is 0x"
                            + Integer.toHexString(expected[i]) + ", got 0x"
                            + Integer.toHexString(ops.get(i)));
    }

    public static void main(String[] args) throws Exception {
        ArgSlotShapeTest t = new ArgSlotShapeTest();
        check(t.addTwo(2, 3) == 5, "addTwo returns 5");
        check(addTwoStatic(2, 3) == 5, "addTwoStatic returns 5");
        check(t.doubleLocals(1.5, 2.5) == 4.0, "doubleLocals returns 4.0");

        byte[] b = readAll(ArgSlotShapeTest.class
                .getResourceAsStream("ArgSlotShapeTest.class"));
        checkOps(b, "addTwo", new int[] { 0x1b, 0x1c, 0x60, 0xac });
        checkOps(b, "addTwoStatic", new int[] { 0x1a, 0x1b, 0x60, 0xac });
        checkOps(b, "doubleLocals", new int[] { 0x27, 0x29, 0x63, 0xaf });

        System.out.println("PASS (" + passed + " assertions)");
    }
}
