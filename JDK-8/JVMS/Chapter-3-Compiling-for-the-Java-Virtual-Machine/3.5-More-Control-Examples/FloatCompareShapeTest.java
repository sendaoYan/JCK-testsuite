/*
 * @test
 * @summary JVMS 3.5 (Java SE 8): for a floating-point comparison the compiler
 *          picks dcmpg with ifge for d < 100.0 (pushing 1 for NaN) and dcmpl
 *          with ifle for d > 100.0 (pushing -1 for NaN), so a NaN operand takes
 *          the else branch in both cases.
 * @run main FloatCompareShapeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FloatCompareShapeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    int lessThan100(double d) {
        if (d < 100.0) {
            return 1;
        } else {
            return -1;
        }
    }

    int greaterThan100(double d) {
        if (d > 100.0) {
            return 1;
        } else {
            return -1;
        }
    }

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

    static Map<String, byte[]> methodCodes(byte[] b) throws Exception {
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
        Map<String, byte[]> out = new HashMap<String, byte[]>();
        for (int i = 0; i < mc; i++) {
            d.readUnsignedShort();
            String name = utf[d.readUnsignedShort()];
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            byte[] code = null;
            for (int j = 0; j < ac; j++) {
                d.readUnsignedShort(); int len = d.readInt();
                byte[] attr = new byte[len]; d.readFully(attr);
                if (code == null && len >= 8) {
                    int clen = u4(attr, 4);
                    if (clen > 0 && 8 + clen <= len) {
                        code = new byte[clen];
                        System.arraycopy(attr, 8, code, 0, clen);
                    }
                }
            }
            out.put(name, code);
        }
        return out;
    }

    static List<Integer> opcodes(byte[] code) {
        List<Integer> out = new ArrayList<Integer>();
        for (int pc = 0; pc < code.length; pc += insnLen(code, pc))
            out.add(code[pc] & 0xff);
        return out;
    }

    static boolean hasAdjacent(List<Integer> ops, int first, int second) {
        for (int i = 0; i + 1 < ops.size(); i++)
            if (ops.get(i) == first && ops.get(i + 1) == second) return true;
        return false;
    }

    public static void main(String[] args) throws Exception {
        FloatCompareShapeTest t = new FloatCompareShapeTest();
        check(t.lessThan100(99.9) == 1, "lessThan100(99.9) == 1");
        check(t.lessThan100(100.0) == -1, "lessThan100(100.0) == -1");
        check(t.lessThan100(Double.NaN) == -1, "lessThan100(NaN) == -1");
        check(t.lessThan100(Double.POSITIVE_INFINITY) == -1,
                "lessThan100(+Inf) == -1");
        check(t.greaterThan100(100.1) == 1, "greaterThan100(100.1) == 1");
        check(t.greaterThan100(100.0) == -1, "greaterThan100(100.0) == -1");
        check(t.greaterThan100(Double.NaN) == -1, "greaterThan100(NaN) == -1");
        check(t.greaterThan100(Double.NEGATIVE_INFINITY) == -1,
                "greaterThan100(-Inf) == -1");

        Map<String, byte[]> codes = methodCodes(readAll(FloatCompareShapeTest.class
                .getResourceAsStream("FloatCompareShapeTest.class")));
        List<Integer> lt = opcodes(codes.get("lessThan100"));
        check(lt.contains(0x98), "lessThan100 uses dcmpg (0x98)");
        check(hasAdjacent(lt, 0x98, 0x9c), "lessThan100 uses dcmpg followed by ifge");
        check(!lt.contains(0x97), "lessThan100 does not use dcmpl");

        List<Integer> gt = opcodes(codes.get("greaterThan100"));
        check(gt.contains(0x97), "greaterThan100 uses dcmpl (0x97)");
        check(hasAdjacent(gt, 0x97, 0x9e), "greaterThan100 uses dcmpl followed by ifle");
        check(!gt.contains(0x98), "greaterThan100 does not use dcmpg");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
