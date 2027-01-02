/*
 * @test
 * @summary JVMS 3.10 (Java SE 8): a switch whose expression has type byte,
 *          char or short is promoted to int; the compiled method loads the
 *          argument with iload and uses tableswitch/lookupswitch directly with
 *          no i2b/i2c/i2s conversion before the switch.
 * @run main ShortSwitchPromotionTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShortSwitchPromotionTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int shortSwitch(short s) {
        switch (s) { case 1: return 10; case 2: return 20; default: return -1; }
    }
    static int charSwitch(char c) {
        switch (c) { case 'a': return 1; case 'b': return 2; default: return -1; }
    }
    static int byteSwitch(byte b) {
        switch (b) { case -1: return -1; case 0: return 0; case 1: return 1; default: return 9; }
    }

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

    public static void main(String[] args) throws Exception {
        check(shortSwitch((short) 1) == 10 && shortSwitch((short) 3) == -1,
                "short switch behaviour");
        check(charSwitch('a') == 1 && charSwitch('z') == -1, "char switch behaviour");
        check(byteSwitch((byte) 1) == 1 && byteSwitch((byte) 5) == 9,
                "byte switch behaviour");

        Map<String, byte[]> codes = methodCodes(readAll(ShortSwitchPromotionTest.class
                .getResourceAsStream("ShortSwitchPromotionTest.class")));
        String[] names = { "shortSwitch", "charSwitch", "byteSwitch" };
        for (String name : names) {
            byte[] code = codes.get(name);
            List<Integer> ops = new ArrayList<Integer>();
            for (int pc = 0; pc < code.length; pc += insnLen(code, pc))
                ops.add(code[pc] & 0xff);
            check(ops.get(0) == 0x1a, name + " loads the argument with iload_0");
            check(ops.contains(0xaa) || ops.contains(0xab),
                    name + " uses tableswitch or lookupswitch");
            check(!ops.contains(0x91) && !ops.contains(0x92) && !ops.contains(0x93),
                    name + " has no i2b/i2c/i2s conversion before the switch");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
