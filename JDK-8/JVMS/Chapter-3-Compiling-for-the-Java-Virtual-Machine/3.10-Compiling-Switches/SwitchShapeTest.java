/*
 * @test
 * @summary JVMS 3.10: a dense int switch compiles to a tableswitch whose low
 *          and high bounds match the case range, a sparse int switch compiles
 *          to a lookupswitch whose match-offset pairs are sorted in
 *          increasing signed key order, and a switch on a narrow integral type
 *          is promoted to int and uses the same instructions.  All targets are
 *          offsets inside the method's code array.
 * @run main SwitchShapeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;

public class SwitchShapeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int dense(int i) {
        switch (i) {
            case 0: return 0;
            case 1: return 1;
            case 2: return 2;
            default: return -1;
        }
    }

    static int sparse(int i) {
        switch (i) {
            case -100: return -1;
            case 0: return 0;
            case 100: return 1;
            default: return -1;
        }
    }

    static int shortSwitch(short s) {
        switch (s) {
            case 1: return 10;
            case 2: return 20;
            default: return -1;
        }
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static int u4(byte[] b, int off) {
        return ((b[off] & 0xff) << 24) | ((b[off + 1] & 0xff) << 16)
             | ((b[off + 2] & 0xff) << 8) | (b[off + 3] & 0xff);
    }

    static int u2(byte[] b, int off) {
        return ((b[off] & 0xff) << 8) | (b[off + 1] & 0xff);
    }

    // Returns { code bytes } of each method keyed by name.
    static java.util.Map<String, byte[]> methodCodes(byte[] b) throws Exception {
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
                    int clen = u4(attr, 4);
                    if (clen > 0 && 8 + clen <= len) {
                        firstCode = new byte[clen];
                        System.arraycopy(attr, 8, firstCode, 0, clen);
                    }
                }
            }
            code.put(utf[nameIdx], firstCode);
        }
        return code;
    }

    static int findOpcode(byte[] code, int opcode) {
        for (int i = 0; i < code.length; i++) {
            if ((code[i] & 0xff) == opcode) return i;
        }
        return -1;
    }

    public static void main(String[] args) throws Exception {
        // Behaviour: each switch selects the right case and default.
        check(dense(0) == 0 && dense(1) == 1 && dense(2) == 2 && dense(3) == -1,
                "dense switch behaviour");
        check(sparse(-100) == -1 && sparse(0) == 0 && sparse(100) == 1 && sparse(50) == -1,
                "sparse switch behaviour");
        check(shortSwitch((short) 1) == 10 && shortSwitch((short) 2) == 20
                && shortSwitch((short) 3) == -1, "short switch behaviour");

        byte[] b = readAll(SwitchShapeTest.class
                .getResourceAsStream("SwitchShapeTest.class"));
        java.util.Map<String, byte[]> codes = methodCodes(b);

        // Dense switch -> tableswitch (0xAA) with low=0, high=2.
        byte[] dc = codes.get("dense");
        int tpc = findOpcode(dc, 0xAA);
        check(tpc >= 0, "dense switch emits tableswitch (0xAA)");
        int pad = (4 - ((tpc + 1) % 4)) % 4;
        int base = tpc + 1 + pad;
        int tdefault = u4(dc, base);
        int low = u4(dc, base + 4);
        int high = u4(dc, base + 8);
        check(low == 0 && high == 2, "tableswitch low=0 high=2, got " + low + ".." + high);
        int ntargets = high - low + 1;
        check(base + 12 + ntargets * 4 <= dc.length, "tableswitch table fits in code array");
        check(tdefault >= 0 && tdefault < dc.length, "tableswitch default target in code");
        for (int k = 0; k < ntargets; k++) {
            int target = u4(dc, base + 12 + k * 4);
            check(target >= 0 && target < dc.length,
                    "tableswitch case " + (low + k) + " target in code");
        }
        check(findOpcode(dc, 0xAB) < 0, "dense switch does not emit lookupswitch");

        // Sparse switch -> lookupswitch (0xAB) with sorted keys -100, 0, 100.
        byte[] sc = codes.get("sparse");
        int lpc = findOpcode(sc, 0xAB);
        check(lpc >= 0, "sparse switch emits lookupswitch (0xAB)");
        int lpad = (4 - ((lpc + 1) % 4)) % 4;
        int lbase = lpc + 1 + lpad;
        int ldefault = u4(sc, lbase);
        int npairs = u4(sc, lbase + 4);
        check(npairs == 3, "lookupswitch npairs == 3, got " + npairs);
        check(ldefault >= 0 && ldefault < sc.length, "lookupswitch default target in code");
        int prev = Integer.MIN_VALUE;
        int[] expectedKeys = {-100, 0, 100};
        for (int k = 0; k < npairs; k++) {
            int key = u4(sc, lbase + 8 + k * 8);
            int target = u4(sc, lbase + 12 + k * 8);
            check(key > prev, "lookupswitch keys strictly increasing at " + k);
            prev = key;
            check(key == expectedKeys[k], "lookupswitch key[" + k + "] == " + expectedKeys[k]
                    + ", got " + key);
            check(target >= 0 && target < sc.length, "lookupswitch target for key " + key + " in code");
        }
        check(findOpcode(sc, 0xAA) < 0, "sparse switch does not emit tableswitch");

        // short switch is promoted to int and uses tableswitch or lookupswitch.
        byte[] shc = codes.get("shortSwitch");
        check(findOpcode(shc, 0xAA) >= 0 || findOpcode(shc, 0xAB) >= 0,
                "short switch is compiled with an int switch instruction");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
