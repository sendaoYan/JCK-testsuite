/*
 * @test
 * @summary JVMS 2.11 (Java SE 8): multi-byte operands of Java Virtual Machine
 *          instructions are stored big-endian (high byte first); tableswitch
 *          and lookupswitch are padded with 0-3 zero bytes so that the default
 *          offset starts at a 4-byte-aligned address; all other instructions
 *          are single-byte aligned.
 * @compile EncodingConstants.java
 * @run main InstructionEncodingTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class InstructionEncodingTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int sipush1000() { return 1000; }
    static int incNeg(int i) { i += -128; return i; }
    static int wideInc(int i) { i += 200; return i; }
    static int sw0(int x) {
        switch (x) { case 0: return 0; case 1: return 1; case 2: return 2; default: return -1; }
    }
    static int swNeg(int x) {
        switch (-x) { case 0: return 0; case 1: return 1; case 2: return 2; default: return -1; }
    }
    static int sw1(int x) {
        int y = x;
        switch (y) { case 0: return 0; case 1: return 1; case 2: return 2; default: return -1; }
    }
    static int swLong(int x) {
        long l = x;
        switch (x) { case 0: return 0; case 1: return 1; case 2: return 2; default: return -1; }
    }
    static int sparse(int x) {
        switch (x) { case -100: return -1; case 0: return 0; case 100: return 1; default: return -1; }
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

    static class ClassData {
        int[] tag;
        String[] utf;
        long[] num;
        int[] classIdx;
        int[] ref1, ref2;
        Map<String, byte[]> codes = new HashMap<String, byte[]>();
    }

    static ClassData parse(byte[] b) throws Exception {
        ClassData cd = new ClassData();
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        cd.tag = new int[n]; cd.utf = new String[n]; cd.num = new long[n];
        cd.classIdx = new int[n]; cd.ref1 = new int[n]; cd.ref2 = new int[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            cd.tag[i] = t;
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                cd.utf[i] = new String(s, "UTF-8");
            } else if (t == 3 || t == 4) cd.num[i] = d.readInt();
            else if (t == 5 || t == 6) { cd.num[i] = d.readLong(); i++; }
            else if (t == 7) cd.classIdx[i] = d.readUnsignedShort();
            else if (t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
            else if (t == 9 || t == 10 || t == 11 || t == 12 || t == 17 || t == 18) {
                cd.ref1[i] = d.readUnsignedShort(); cd.ref2[i] = d.readUnsignedShort();
            } else if (t == 15) { d.readUnsignedByte(); d.readUnsignedShort(); }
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
            String name = cd.utf[d.readUnsignedShort()];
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
            cd.codes.put(name, code);
        }
        return cd;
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

    static List<int[]> insns(byte[] code) {
        List<int[]> out = new ArrayList<int[]>();
        for (int pc = 0; pc < code.length; pc += insnLen(code, pc))
            out.add(new int[] { pc, code[pc] & 0xff });
        return out;
    }

    static int find(byte[] code, int op) {
        for (int[] in : insns(code)) if (in[1] == op) return in[0];
        return -1;
    }

    // Verifies 4-byte alignment and zero padding of a switch at pc; returns
    // the number of padding bytes (0..3).
    static int checkSwitchPadding(byte[] code, int pc, String what) {
        int base = (pc + 1 + 3) & ~3;
        check(base % 4 == 0, what + ": default offset starts at a 4-byte boundary");
        for (int i = pc + 1; i < base; i++)
            check(code[i] == 0, what + ": padding byte at " + i + " is zero");
        int pad = base - (pc + 1);
        check(pad >= 0 && pad <= 3, what + ": padding is 0..3 bytes, got " + pad);
        return pad;
    }

    public static void main(String[] args) throws Exception {
        ClassData self = parse(readAll(InstructionEncodingTest.class
                .getResourceAsStream("InstructionEncodingTest.class")));
        ClassData helper = parse(readAll(InstructionEncodingTest.class
                .getResourceAsStream("EncodingConstants.class")));

        // sipush 1000 -> 0x11 0x03 0xE8 (big-endian).
        byte[] sp = self.codes.get("sipush1000");
        check((sp[0] & 0xff) == 0x11, "sipush1000 starts with sipush (0x11)");
        check((sp[1] & 0xff) == 0x03 && (sp[2] & 0xff) == 0xE8,
                "sipush 1000 operand bytes are 03 E8 (big-endian)");
        check((short) u2(sp, 1) == 1000, "sipush operand decodes to 1000");

        // ldc_w: 2-byte constant pool index stored big-endian; index >= 256.
        byte[] highCode = helper.codes.get("high");
        int firstLdc = -1, firstLdcW = -1, lastLdcW = -1;
        for (int[] in : insns(highCode)) {
            if (in[1] == 0x12 && firstLdc < 0) firstLdc = in[0];
            if (in[1] == 0x13) {
                if (firstLdcW < 0) firstLdcW = in[0];
                lastLdcW = in[0];
                int idx = u2(highCode, in[0] + 1);
                check(idx >= 256, "ldc_w index >= 256, got " + idx);
                check(((highCode[in[0] + 1] & 0xff) << 8 | (highCode[in[0] + 2] & 0xff)) == idx,
                        "ldc_w index bytes are big-endian");
                check(helper.tag[idx] == 3,
                        "ldc_w operand points to CONSTANT_Integer");
            }
        }
        check(firstLdc >= 0, "high() uses ldc for the first small-index constant");
        check(firstLdcW >= 0, "high() uses ldc_w once the constant pool exceeds 255");
        int firstLdcIdx = highCode[firstLdc + 1] & 0xff;
        check(firstLdcIdx < 256 && helper.tag[firstLdcIdx] == 3
                && helper.num[firstLdcIdx] == 100000,
                "ldc loads CONSTANT_Integer 100000");
        int lastLdcWIdx = u2(highCode, lastLdcW + 1);
        check(helper.tag[lastLdcWIdx] == 3 && helper.num[lastLdcWIdx] == 100299,
                "last ldc_w loads CONSTANT_Integer 100299, got " + helper.num[lastLdcWIdx]);

        // Branch offsets: 16-bit signed big-endian; branchFar jumps over >255 bytes.
        byte[] far = helper.codes.get("branchFar");
        boolean sawFarBranch = false;
        for (int[] in : insns(far)) {
            int op = in[1];
            if (op >= 0x99 && op <= 0xa8) {
                int b1 = far[in[0] + 1] & 0xff, b2 = far[in[0] + 2] & 0xff;
                int off = (short) ((b1 << 8) | b2);
                if (off > 255) {
                    sawFarBranch = true;
                    check(b1 == ((off >> 8) & 0xff), "branch offset high byte first");
                    int target = in[0] + off;
                    check(target > in[0] + 3 && target < far.length,
                            "branch target within code");
                    Set<Integer> boundaries = new HashSet<Integer>();
                    for (int[] j : insns(far)) boundaries.add(j[0]);
                    check(boundaries.contains(target),
                            "branch target " + target + " is an instruction boundary");
                }
            }
        }
        check(sawFarBranch, "branchFar has a branch offset > 255 (non-zero high byte)");

        // iinc: index and signed byte constant; wide iinc uses 16-bit
        // big-endian index and constant.
        byte[] inc = self.codes.get("incNeg");
        int ip = find(inc, 0x84);
        check(ip >= 0, "incNeg uses iinc (0x84)");
        check((inc[ip + 1] & 0xff) == 0 && (byte) inc[ip + 2] == -128,
                "iinc 0, -128 encoded as 84 00 80");
        byte[] wide = self.codes.get("wideInc");
        int wp = find(wide, 0xc4);
        check(wp >= 0 && (wide[wp + 1] & 0xff) == 0x84,
                "wideInc uses wide iinc (c4 84)");
        check((wide[wp + 2] & 0xff) == 0 && (wide[wp + 3] & 0xff) == 0,
                "wide iinc index 0 big-endian (00 00)");
        check((wide[wp + 4] & 0xff) == 0 && (wide[wp + 5] & 0xff) == 0xC8,
                "wide iinc constant 200 big-endian (00 C8)");

        // tableswitch padding: methods positioned at pcs with all four padding
        // lengths (0..3).
        Set<Integer> pads = new HashSet<Integer>();
        String[] swNames = { "sw0", "swNeg", "sw1", "swLong" };
        for (String name : swNames) {
            byte[] code = self.codes.get(name);
            int pc = find(code, 0xaa);
            check(pc >= 0, name + " uses tableswitch (0xaa)");
            pads.add(checkSwitchPadding(code, pc, name));
            int base = (pc + 1 + 3) & ~3;
            int low = u4(code, base + 4), high = u4(code, base + 8);
            check(low == 0 && high == 2, name + " tableswitch covers 0..2");
            int def = u4(code, base);
            Set<Integer> boundaries = new HashSet<Integer>();
            for (int[] in : insns(code)) boundaries.add(in[0]);
            check(boundaries.contains(pc + def),
                    name + " default target is an instruction boundary");
            for (int k = 0; k < 3; k++) {
                int target = u4(code, base + 12 + k * 4);
                check(boundaries.contains(pc + target),
                        name + " case " + k + " target is an instruction boundary");
            }
        }
        check(pads.contains(0) && pads.contains(1) && pads.contains(2) && pads.contains(3),
                "observed all four tableswitch padding lengths 0..3, got " + pads);

        // lookupswitch is padded the same way and its keys are sorted.
        byte[] sparse = self.codes.get("sparse");
        int lp = find(sparse, 0xab);
        check(lp >= 0, "sparse uses lookupswitch (0xab)");
        checkSwitchPadding(sparse, lp, "sparse");
        int lbase = (lp + 1 + 3) & ~3;
        int npairs = u4(sparse, lbase + 4);
        check(npairs == 3, "lookupswitch npairs == 3");
        Set<Integer> boundaries = new HashSet<Integer>();
        for (int[] in : insns(sparse)) boundaries.add(in[0]);
        check(boundaries.contains(lp + u4(sparse, lbase)),
                "lookupswitch default target boundary");
        int prev = Integer.MIN_VALUE;
        for (int k = 0; k < npairs; k++) {
            int key = u4(sparse, lbase + 8 + k * 8);
            int target = u4(sparse, lbase + 12 + k * 8);
            check(key > prev, "lookupswitch keys sorted");
            prev = key;
            check(boundaries.contains(lp + target), "lookupswitch target boundary");
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
