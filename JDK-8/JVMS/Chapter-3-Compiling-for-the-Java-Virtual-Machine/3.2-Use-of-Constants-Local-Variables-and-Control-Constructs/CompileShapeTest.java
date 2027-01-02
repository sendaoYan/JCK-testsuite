/*
 * @test
 * @summary JVMS 3.2: the compiler uses type-specific instructions for the
 *          control constructs -- iconst/bipush/iinc/if_icmp for an int loop,
 *          dconst/dadd/dcmpg with no dinc for a double loop, i2s around int
 *          operations for a short loop, and two local-variable slots per
 *          double parameter (max_locals 4 for two double parameters).
 * @run main CompileShapeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;

public class CompileShapeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void spin() { int i; for (i = 0; i < 100; i++) { } }
    static void dspin() { double i; for (i = 0.0; i < 100.0; i++) { } }
    static void sspin() { short i; for (i = 0; i < 100; i++) { } }
    static double doubleLocals(double d1, double d2) { return d1 + d2; }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static class MethodCode {
        byte[] code;
        int maxStack, maxLocals;
    }

    static java.util.Map<String, MethodCode> methods(byte[] b) throws Exception {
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
        java.util.Map<String, MethodCode> out = new java.util.HashMap<String, MethodCode>();
        for (int i = 0; i < mc; i++) {
            d.readUnsignedShort();
            int nameIdx = d.readUnsignedShort();
            d.readUnsignedShort();
            int ac = d.readUnsignedShort();
            MethodCode m = null;
            for (int j = 0; j < ac; j++) {
                d.readUnsignedShort(); int len = d.readInt();
                byte[] attr = new byte[len]; d.readFully(attr);
                if (m == null && len >= 8) {
                    int clen = ((attr[4] & 0xff) << 24) | ((attr[5] & 0xff) << 16)
                             | ((attr[6] & 0xff) << 8) | (attr[7] & 0xff);
                    if (clen > 0 && 8 + clen <= len) {
                        m = new MethodCode();
                        m.maxStack = ((attr[0] & 0xff) << 8) | (attr[1] & 0xff);
                        m.maxLocals = ((attr[2] & 0xff) << 8) | (attr[3] & 0xff);
                        m.code = new byte[clen];
                        System.arraycopy(attr, 8, m.code, 0, clen);
                    }
                }
            }
            out.put(utf[nameIdx], m);
        }
        return out;
    }

    static boolean has(byte[] code, int op) {
        for (byte x : code) if ((x & 0xff) == op) return true;
        return false;
    }

    static boolean hasOpOperand(byte[] code, int op, int operand) {
        for (int i = 0; i + 1 < code.length; i++) {
            if ((code[i] & 0xff) == op && (code[i + 1] & 0xff) == operand) return true;
        }
        return false;
    }

    public static void main(String[] args) throws Exception {
        // Smoke-execute the loops (they terminate).
        spin(); dspin(); sspin();
        check(doubleLocals(1.5, 2.5) == 4.0, "doubleLocals adds two doubles");

        byte[] b = readAll(CompileShapeTest.class.getResourceAsStream("CompileShapeTest.class"));
        java.util.Map<String, MethodCode> ms = methods(b);

        // int loop: iconst_0, bipush 100, iinc, conditional int compare, no FP ops.
        byte[] spinCode = ms.get("spin").code;
        check(has(spinCode, 0x03), "int loop uses iconst_0");
        check(hasOpOperand(spinCode, 0x10, 100), "int loop uses bipush 100");
        check(has(spinCode, 0x84), "int loop increments with iinc");
        check(has(spinCode, 0xA1) || has(spinCode, 0xA2), "int loop uses if_icmplt/if_icmpge");
        check(!has(spinCode, 0x63), "int loop has no dadd");

        // double loop: dconst_0, dconst_1, dadd, ldc2_w 100.0, dcmpg + iflt/ifge;
        // there is no dinc instruction so the increment is dadd.
        byte[] dspinCode = ms.get("dspin").code;
        check(has(dspinCode, 0x0E) && has(dspinCode, 0x0F), "double loop uses dconst_0 and dconst_1");
        check(has(dspinCode, 0x63), "double loop increments with dadd (no dinc exists)");
        check(!has(dspinCode, 0x84), "double loop does not use iinc");
        check(has(dspinCode, 0x14), "double loop loads 100.0 with ldc2_w");
        check(has(dspinCode, 0x97) || has(dspinCode, 0x98), "double loop compares with dcmpl/dcmpg");
        check(has(dspinCode, 0x9B) || has(dspinCode, 0x9C), "double loop branches with iflt/ifge");

        // short loop: int arithmetic followed by i2s truncation.
        byte[] sspinCode = ms.get("sspin").code;
        check(has(sspinCode, 0x93), "short loop truncates with i2s");
        check(has(sspinCode, 0x60), "short loop adds with iadd");
        check(has(sspinCode, 0x04), "short loop increments with iconst_1");

        // double parameters occupy two local slots each: slots 0-1 and 2-3.
        MethodCode dl = ms.get("doubleLocals");
        check(dl.maxLocals == 4, "two double parameters reserve 4 local slots, got " + dl.maxLocals);
        check(dl.code[0] == 0x26 && dl.code[1] == 0x28,
                "doubleLocals loads d1 from slot 0 and d2 from slot 2 (two-slot values)");
        check(has(dl.code, 0x63) && has(dl.code, 0xAF), "doubleLocals uses dadd and dreturn");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
