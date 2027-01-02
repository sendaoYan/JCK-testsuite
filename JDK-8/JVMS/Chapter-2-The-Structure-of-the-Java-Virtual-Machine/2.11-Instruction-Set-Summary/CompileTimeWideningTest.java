/*
 * @test
 * @summary JVMS 2.11.1 (Java SE 8): byte and short literals are sign-extended
 *          to int, boolean and char literals are zero-extended to int, and
 *          byte/short/char/boolean values are handled by int instructions
 *          (iadd followed by i2b/i2c/i2s); arrays of boolean/byte use baload,
 *          short uses saload and char uses caload; pop2 cannot pop a single
 *          category-1 int.
 * @compile Pop2SingleInt.jasm
 * @run main CompileTimeWideningTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CompileTimeWideningTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static byte byteConst() { return -1; }
    static short shortConst() { return -200; }
    static char charConst() { return 'a'; }
    static boolean boolConst() { return true; }
    static char incChar(char c) { c++; return c; }
    static byte incByte(byte b) { b += 1; return b; }
    static boolean notBool(boolean b) { return !b; }
    static byte getByte(byte[] a, int i) { return a[i]; }
    static short getShort(short[] a, int i) { return a[i]; }
    static char getChar(char[] a, int i) { return a[i]; }
    static boolean getBool(boolean[] a, int i) { return a[i]; }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static int u2(byte[] c, int i) { return ((c[i] & 0xff) << 8) | (c[i + 1] & 0xff); }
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

    static List<Integer> ops(byte[] code) {
        List<Integer> out = new ArrayList<Integer>();
        for (int pc = 0; pc < code.length; pc += insnLen(code, pc))
            out.add(code[pc] & 0xff);
        return out;
    }

    static void checkOps(Map<String, byte[]> codes, String name, int[] expected) {
        List<Integer> got = ops(codes.get(name));
        check(got.size() == expected.length,
                name + " has " + expected.length + " instructions, got " + got.size());
        for (int i = 0; i < expected.length; i++)
            check(got.get(i) == expected[i],
                    name + " instruction " + i + " is 0x"
                            + Integer.toHexString(expected[i]) + ", got 0x"
                            + Integer.toHexString(got.get(i)));
    }

    public static void main(String[] args) throws Exception {
        // Behaviour: widening of narrow values and array element loads.
        check(byteConst() == -1 && shortConst() == -200 && charConst() == 'a'
                && boolConst(), "narrow constants have their values");
        check(incChar('a') == 'b', "char increment wraps in 16 bits");
        check(incByte((byte) 127) == (byte) -128, "byte increment truncates with i2b");
        check(!notBool(true) && notBool(false), "boolean negation works");
        check(getByte(new byte[] { -1 }, 0) == -1, "byte array element sign-extended");
        check(getShort(new short[] { -2 }, 0) == -2, "short array element sign-extended");
        check(getChar(new char[] { '\uffff' }, 0) == '\uffff', "char array element zero-extended");
        check(getBool(new boolean[] { true }, 0), "boolean array element true");

        byte[] b = readAll(CompileTimeWideningTest.class
                .getResourceAsStream("CompileTimeWideningTest.class"));
        Map<String, byte[]> codes = methodCodes(b);

        // Literals: byte/short sign-extend, char/boolean zero-extend to int.
        checkOps(codes, "byteConst", new int[] { 0x02, 0xac });          // iconst_m1; ireturn
        checkOps(codes, "shortConst", new int[] { 0x11, 0xac });         // sipush -200; ireturn
        checkOps(codes, "charConst", new int[] { 0x10, 0xac });          // bipush 97; ireturn
        checkOps(codes, "boolConst", new int[] { 0x04, 0xac });          // iconst_1; ireturn
        byte[] sc = codes.get("shortConst");
        check((short) u2(sc, 1) == -200, "shortConst sipush operand is -200");
        byte[] cc = codes.get("charConst");
        check(cc[1] == 97, "charConst bipush operand is 97 ('a')");

        // Increments are int iadd followed by i2c / i2b truncation.
        List<Integer> ci = ops(codes.get("incChar"));
        check(ci.contains(0x60) && ci.contains(0x92),
                "char++ uses int iadd followed by i2c");
        check(ci.indexOf(0x60) + 1 == ci.indexOf(0x92),
                "i2c immediately follows iadd in char++");
        List<Integer> bi = ops(codes.get("incByte"));
        check(bi.contains(0x60) && bi.contains(0x91),
                "byte += 1 uses int iadd followed by i2b");
        check(bi.indexOf(0x60) + 1 == bi.indexOf(0x91),
                "i2b immediately follows iadd in byte += 1");

        // Boolean negation uses only int and branch instructions (iload_0,
        // ifne, iconst_1, goto, iconst_0, ireturn).
        List<Integer> nb = ops(codes.get("notBool"));
        check(nb.get(0) == 0x1a, "boolean negation loads int with iload_0");
        check(nb.contains(0x9a) || nb.contains(0x99),
                "boolean negation branches on int (ifne/ifeq)");
        check(nb.contains(0x04) && nb.contains(0x03),
                "boolean negation produces iconst_1 / iconst_0 int values");
        check(nb.get(nb.size() - 1) == 0xac, "boolean method returns with ireturn");

        // Array loads: baload for boolean/byte, saload for short, caload for char.
        checkOps(codes, "getByte", new int[] { 0x2a, 0x1b, 0x33, 0xac });
        checkOps(codes, "getBool", new int[] { 0x2a, 0x1b, 0x33, 0xac });
        checkOps(codes, "getShort", new int[] { 0x2a, 0x1b, 0x35, 0xac });
        checkOps(codes, "getChar", new int[] { 0x2a, 0x1b, 0x34, 0xac });

        // pop2 on a single int is rejected at verification.
        boolean pop2Rejected = false;
        try {
            Class.forName("Pop2SingleInt");
        } catch (VerifyError expected) {
            pop2Rejected = true;
        }
        check(pop2Rejected, "pop2 on a single int rejected with VerifyError");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
