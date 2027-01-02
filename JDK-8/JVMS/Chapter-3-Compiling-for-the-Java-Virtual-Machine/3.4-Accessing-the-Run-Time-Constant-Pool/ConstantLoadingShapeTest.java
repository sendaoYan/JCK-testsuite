/*
 * @test
 * @summary JVMS 3.4 (Java SE 8): small int constants use bipush, large int
 *          constants use ldc, small long constants use lconst_1, and long and
 *          double constants are loaded with ldc2_w from the run-time constant
 *          pool.
 * @run main ConstantLoadingShapeTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConstantLoadingShapeTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    void useManyNumeric() {
        int i = 100;
        int j = 1000000;
        long l1 = 1;
        long l2 = 0xffffffffL;
        double d = 2.2;
        if (i + j + l1 + l2 + d == 0.0) throw new AssertionError();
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

    static class Parsed {
        int[] tag;
        long[] num;
        byte[] useManyCode;
    }

    static Parsed parse(byte[] b) throws Exception {
        Parsed p = new Parsed();
        DataInputStream d = new DataInputStream(new java.io.ByteArrayInputStream(b));
        d.readInt(); d.readUnsignedShort(); d.readUnsignedShort();
        int n = d.readUnsignedShort();
        p.tag = new int[n]; p.num = new long[n];
        String[] utf = new String[n];
        for (int i = 1; i < n; i++) {
            int t = d.readUnsignedByte();
            p.tag[i] = t;
            if (t == 1) {
                int len = d.readUnsignedShort(); byte[] s = new byte[len]; d.readFully(s);
                utf[i] = new String(s, "UTF-8");
            } else if (t == 3 || t == 4) p.num[i] = d.readInt();
            else if (t == 5 || t == 6) { p.num[i] = d.readLong(); i++; }
            else if (t == 7 || t == 8 || t == 16 || t == 19 || t == 20) d.readUnsignedShort();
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
                if ("useManyNumeric".equals(name) && len >= 8) {
                    int clen = u4(attr, 4);
                    if (clen > 0 && 8 + clen <= len) {
                        p.useManyCode = new byte[clen];
                        System.arraycopy(attr, 8, p.useManyCode, 0, clen);
                    }
                }
            }
        }
        return p;
    }

    public static void main(String[] args) throws Exception {
        new ConstantLoadingShapeTest().useManyNumeric();

        Parsed p = parse(readAll(ConstantLoadingShapeTest.class
                .getResourceAsStream("ConstantLoadingShapeTest.class")));
        byte[] c = p.useManyCode;
        check(c != null, "useManyNumeric has Code");

        // Expected sequence of instructions (offsets computed by javac 8).
        // 0: bipush 100; 2: istore_1; 3: ldc #Integer 1000000; 5: istore_2;
        // 6: lconst_1; 7: lstore_3; 8: ldc2_w #Long 0xffffffffL; 11: lstore 5;
        // 13: ldc2_w #Double 2.2; 16: dstore 7; 18: return
        check((c[0] & 0xff) == 0x10 && (c[1] & 0xff) == 100,
                "small int 100 uses bipush 100");
        check((c[2] & 0xff) == 0x3c, "bipush result stored with istore_1");
        check((c[3] & 0xff) == 0x12, "large int 1000000 uses ldc");
        int intIdx = c[4] & 0xff;
        check(p.tag[intIdx] == 3 && p.num[intIdx] == 1000000L,
                "ldc loads CONSTANT_Integer 1000000");
        check((c[5] & 0xff) == 0x3d, "ldc result stored with istore_2");
        check((c[6] & 0xff) == 0x0a, "tiny long 1 uses lconst_1");
        check((c[7] & 0xff) == 0x42, "lconst_1 stored with lstore_3");
        check((c[8] & 0xff) == 0x14, "long 0xffffffffL uses ldc2_w");
        int longIdx = u2(c, 9);
        check(p.tag[longIdx] == 5 && p.num[longIdx] == 0xffffffffL,
                "ldc2_w loads CONSTANT_Long 0xffffffffL");
        check((c[11] & 0xff) == 0x37 && (c[12] & 0xff) == 5,
                "long stored with lstore 5 (two slots)");
        check((c[13] & 0xff) == 0x14, "double 2.2 uses ldc2_w");
        int doubleIdx = u2(c, 14);
        check(p.tag[doubleIdx] == 6
                && Double.doubleToRawLongBits(Double.longBitsToDouble(p.num[doubleIdx]))
                   == Double.doubleToRawLongBits(2.2),
                "ldc2_w loads CONSTANT_Double 2.2");
        check((c[16] & 0xff) == 0x39 && (c[17] & 0xff) == 7,
                "double stored with dstore 7 (two slots)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
