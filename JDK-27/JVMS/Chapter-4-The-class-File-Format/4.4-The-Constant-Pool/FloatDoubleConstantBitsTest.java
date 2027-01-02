/*
 * @test
 * @summary JVMS 4.4.4/4.4.5: CONSTANT_Float and CONSTANT_Double bit patterns
 *          are interpreted as IEEE 754 binary32/binary64 values (+Infinity,
 *          -Infinity, NaN for the specified ranges, s*m*2^(e-150) and
 *          s*m*2^(e-1075) otherwise); CONSTANT_Long high/low words assemble
 *          ((long) high << 32) + low.  Values are supplied through ConstantValue
 *          and read back with reflection preserving the exact raw bits.
 * @run main FloatDoubleConstantBitsTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public class FloatDoubleConstantBitsTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, int v) throws Exception { d.writeInt(v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static Class<?> load(String name, byte[] b) throws Exception {
        Path dir = Files.createTempDirectory("bits");
        try {
            Files.write(dir.resolve(name + ".class"), b);
            try (URLClassLoader cl = new URLClassLoader(new URL[]{dir.toUri().toURL()}, null)) {
                return Class.forName(name, true, cl);
            }
        } finally { deleteRecursively(dir); }
    }

    static class Fld { String name, desc; int tag; long bits; Fld(String n, String d, int t, long b) { name=n; desc=d; tag=t; bits=b; } }

    static byte[] buildClass() throws Exception {
        Fld[] flds = {
            new Fld("fPosInf", "F", 4, 0x7f800000L),
            new Fld("fNegInf", "F", 4, 0xff800000L),
            new Fld("fNaN", "F", 4, 0x7fc00000L),
            new Fld("fNaN2", "F", 4, 0x7f800001L),
            new Fld("fSub", "F", 4, 0x00000001L),
            new Fld("fNegZero", "F", 4, 0x80000000L),
            new Fld("fOne", "F", 4, 0x3f800000L),
            new Fld("dPosInf", "D", 6, 0x7ff0000000000000L),
            new Fld("dNegInf", "D", 6, 0xfff0000000000000L),
            new Fld("dNaN", "D", 6, 0x7ff8000000000000L),
            new Fld("dNaN2", "D", 6, 0x7ff0000000000001L),
            new Fld("dSub", "D", 6, 0x0000000000000001L),
            new Fld("dNegZero", "D", 6, 0x8000000000000000L),
            new Fld("lVal", "J", 5, 0x123456789abcdef0L),
        };
        ByteArrayOutputStream cp = new ByteArrayOutputStream();
        DataOutputStream c = new DataOutputStream(cp);
        u2(c, 0); // constant_pool_count placeholder, patched below
        int count = 1;
        int[] nameIdx = new int[flds.length], descIdx = new int[flds.length], constIdx = new int[flds.length];
        // #1 Utf8 Bits, #2 Class, #3 Utf8 Object, #4 Class Object, #5 ConstantValue
        utf8(c, "Bits"); count++; //1
        u1(c, 7); u2(c, 1); count++; //2
        utf8(c, "java/lang/Object"); count++; //3
        u1(c, 7); u2(c, 3); count++; //4
        utf8(c, "ConstantValue"); count++; //5
        for (int i = 0; i < flds.length; i++) {
            nameIdx[i] = count; utf8(c, flds[i].name); count++;
            descIdx[i] = count; utf8(c, flds[i].desc); count++;
            constIdx[i] = count;
            if (flds[i].tag == 4) { u1(c, 4); u4(c, (int) flds[i].bits); count++; }
            else if (flds[i].tag == 5) { u1(c, 5); c.writeLong(flds[i].bits); count += 2; }
            else if (flds[i].tag == 6) { u1(c, 6); c.writeLong(flds[i].bits); count += 2; }
        }
        byte[] cpBytes = cp.toByteArray();
        cpBytes[0] = (byte) (count >> 8); cpBytes[1] = (byte) count;

        ByteArrayOutputStream o = new ByteArrayOutputStream();
        DataOutputStream d = new DataOutputStream(o);
        d.writeInt(0xCAFEBABE); u2(d, 0); u2(d, 52);
        d.write(cpBytes);
        u2(d, 0x0021); u2(d, 2); u2(d, 4); u2(d, 0);
        u2(d, flds.length);
        for (int i = 0; i < flds.length; i++) {
            u2(d, 0x0019); u2(d, nameIdx[i]); u2(d, descIdx[i]); u2(d, 1);
            u2(d, 5); u4(d, 2); u2(d, constIdx[i]);
        }
        u2(d, 0); u2(d, 0);
        return o.toByteArray();
    }

    public static void main(String[] args) throws Exception {
        Class<?> c = load("Bits", buildClass());
        Object v;

        v = c.getField("fPosInf").get(null);
        check(Float.isInfinite((Float) v) && (Float) v > 0
                && Float.floatToRawIntBits((Float) v) == 0x7f800000,
                "CONSTANT_Float 0x7f800000 is +Infinity");
        v = c.getField("fNegInf").get(null);
        check(Float.isInfinite((Float) v) && (Float) v < 0
                && Float.floatToRawIntBits((Float) v) == 0xff800000,
                "CONSTANT_Float 0xff800000 is -Infinity");
        for (String n : new String[]{"fNaN", "fNaN2"}) {
            float f = (Float) c.getField(n).get(null);
            check(Float.isNaN(f), n + " is NaN");
        }
        float fsub = (Float) c.getField("fSub").get(null);
        check(Float.floatToRawIntBits(fsub) == 1 && fsub == Float.MIN_VALUE,
                "CONSTANT_Float 0x00000001 is smallest subnormal 1.4E-45");
        check(Float.floatToRawIntBits((Float) c.getField("fNegZero").get(null)) == 0x80000000,
                "CONSTANT_Float -0.0 raw bits preserved");
        check(Float.floatToRawIntBits((Float) c.getField("fOne").get(null)) == 0x3f800000,
                "CONSTANT_Float 1.0 raw bits");

        v = c.getField("dPosInf").get(null);
        check(Double.isInfinite((Double) v) && (Double) v > 0
                && Double.doubleToRawLongBits((Double) v) == 0x7ff0000000000000L,
                "CONSTANT_Double 0x7ff0000000000000 is +Infinity");
        v = c.getField("dNegInf").get(null);
        check(Double.isInfinite((Double) v) && (Double) v < 0
                && Double.doubleToRawLongBits((Double) v) == 0xfff0000000000000L,
                "CONSTANT_Double 0xfff0000000000000 is -Infinity");
        for (String n : new String[]{"dNaN", "dNaN2"}) {
            double dv = (Double) c.getField(n).get(null);
            check(Double.isNaN(dv), n + " is NaN");
        }
        double dsub = (Double) c.getField("dSub").get(null);
        check(Double.doubleToRawLongBits(dsub) == 1L && dsub == Double.MIN_VALUE,
                "CONSTANT_Double 0x1 is smallest subnormal 4.9E-324");
        check(Double.doubleToRawLongBits((Double) c.getField("dNegZero").get(null))
                == 0x8000000000000000L, "CONSTANT_Double -0.0 raw bits preserved");

        long l = (Long) c.getField("lVal").get(null);
        check(l == 0x123456789abcdef0L, "CONSTANT_Long high/low words assemble correctly");

        System.out.println("PASS (" + passed + " assertions)");
    }

    static void deleteRecursively(Path p) {
        if (p == null || !Files.exists(p)) return;
        try (java.util.stream.Stream<Path> s = Files.walk(p)) {
            s.sorted(java.util.Comparator.reverseOrder())
             .forEach(x -> { try { Files.deleteIfExists(x); } catch (Exception ignore) { } });
        } catch (Exception ignore) { }
    }
}
