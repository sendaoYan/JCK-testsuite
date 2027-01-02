/*
 * @test
 * @summary JVMS 4.4: CONSTANT_Integer/Float/Long/Double/String and Utf8
 *          entries in the constant pool: long/double entries occupy two slots
 *          (the second slot is unusable), a supplementary character is encoded
 *          in CONSTANT_Utf8 as a six-byte MUTF-8 surrogate pair, and
 *          +-Infinity, NaN and subnormal bit patterns round-trip through the
 *          constant pool and reflection.
 * @run main ConstantPoolValuesTest
 */

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.constantpool.ConstantPool;
import java.lang.classfile.constantpool.ConstantPoolException;
import java.lang.classfile.constantpool.DoubleEntry;
import java.lang.classfile.constantpool.FloatEntry;
import java.lang.classfile.constantpool.LongEntry;
import java.lang.classfile.constantpool.PoolEntry;
import java.lang.classfile.constantpool.Utf8Entry;
import java.util.HashSet;
import java.util.Set;

public class ConstantPoolValuesTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static void u1(DataOutputStream d, int v) throws Exception { d.writeByte(v); }
    static void u2(DataOutputStream d, int v) throws Exception { d.writeShort(v); }
    static void u4(DataOutputStream d, long v) throws Exception { d.writeInt((int) v); }
    static void utf8(DataOutputStream d, String s) throws Exception {
        u1(d, 1); byte[] b = s.getBytes("UTF-8"); u2(d, b.length); d.write(b);
    }

    static byte[] readAll(InputStream in) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] buf = new byte[4096]; int n;
        while ((n = in.read(buf)) >= 0) o.write(buf, 0, n);
        return o.toByteArray();
    }

    static int readU2(byte[] b, int p) { return ((b[p] & 0xFF) << 8) | (b[p + 1] & 0xFF); }

    // Walks the raw constant_pool entries looking for a CONSTANT_Utf8 whose
    // six raw bytes are the MUTF-8 encoding of U+1F600 (ED A0 BD ED B8 80).
    static boolean hasRawMutf8SurrogatePair(byte[] b) {
        int pos = 8; // magic(4) + minor(2) + major(2)
        int cpCount = readU2(b, pos); pos += 2;
        byte[] want = {(byte) 0xED, (byte) 0xA0, (byte) 0xBD,
                       (byte) 0xED, (byte) 0xB8, (byte) 0x80};
        boolean found = false;
        for (int i = 1; i < cpCount; i++) {
            int tag = b[pos++] & 0xFF;
            switch (tag) {
                case 1: {
                    int len = readU2(b, pos); pos += 2;
                    if (len == want.length) {
                        boolean same = true;
                        for (int k = 0; k < len; k++)
                            if (b[pos + k] != want[k]) { same = false; break; }
                        if (same) found = true;
                    }
                    pos += len;
                    break;
                }
                case 3: case 4: pos += 4; break;
                case 5: case 6: pos += 8; i++; break;
                case 7: case 8: case 16: case 19: case 20: pos += 2; break;
                case 15: pos += 3; break;
                case 9: case 10: case 11: case 12: case 17: case 18: pos += 4; break;
                default: throw new AssertionError("unexpected cp tag " + tag);
            }
        }
        return found;
    }

    public static final boolean Z = true;
    public static final byte B = 7;
    public static final char C = 0x1234;
    public static final short S = -2;
    public static final int I = 42;
    public static final long J = 1L << 40;
    public static final float F = 1.5f;
    public static final double D = 2.5d;
    public static final String STR = "hello";
    public static final String SUPP = "\ud83d\ude00";
    public static final double D_POS_INF = Double.POSITIVE_INFINITY;
    public static final double D_NEG_INF = Double.NEGATIVE_INFINITY;
    public static final double D_NAN = Double.NaN;
    public static final double D_SUBNORMAL = Double.MIN_VALUE;
    public static final float F_POS_INF = Float.POSITIVE_INFINITY;
    public static final float F_NAN = Float.NaN;
    public static final float F_SUBNORMAL = Float.MIN_VALUE;

    public static void main(String[] args) throws Exception {
        // CONSTANT_Integer/Float/Long/Double/String and Utf8 values are represented
        // in the constant pool and exposed through reflection (JVMS 4.4).
        check((Boolean) ConstantPoolValuesTest.class.getField("Z").get(null), "boolean constant");
        check(((Byte) ConstantPoolValuesTest.class.getField("B").get(null)) == 7, "byte constant");
        check(((Character) ConstantPoolValuesTest.class.getField("C").get(null)) == 0x1234, "char constant");
        check(((Short) ConstantPoolValuesTest.class.getField("S").get(null)) == -2, "short constant");
        check(((Integer) ConstantPoolValuesTest.class.getField("I").get(null)) == 42, "int constant");
        check(((Long) ConstantPoolValuesTest.class.getField("J").get(null)) == (1L << 40), "long constant");
        check(((Float) ConstantPoolValuesTest.class.getField("F").get(null)) == 1.5f, "float constant");
        check(((Double) ConstantPoolValuesTest.class.getField("D").get(null)) == 2.5d, "double constant");
        check("hello".equals(ConstantPoolValuesTest.class.getField("STR").get(null)), "String constant");
        check("\ud83d\ude00".equals(ConstantPoolValuesTest.class.getField("SUPP").get(null)),
                "supplementary char in String (MUTF-8 surrogate pair)");

        // Bit patterns of special floating-point constants.
        check(Double.doubleToRawLongBits((Double) ConstantPoolValuesTest.class
                .getField("D_POS_INF").get(null)) == Double.doubleToRawLongBits(Double.POSITIVE_INFINITY),
                "+Infinity double bits");
        check(Double.doubleToRawLongBits((Double) ConstantPoolValuesTest.class
                .getField("D_NEG_INF").get(null)) == Double.doubleToRawLongBits(Double.NEGATIVE_INFINITY),
                "-Infinity double bits");
        check(Double.isNaN((Double) ConstantPoolValuesTest.class.getField("D_NAN").get(null)),
                "NaN double constant");
        check(Double.doubleToRawLongBits((Double) ConstantPoolValuesTest.class
                .getField("D_SUBNORMAL").get(null)) == 1L,
                "smallest positive subnormal double bits == 1");
        check(Float.floatToRawIntBits((Float) ConstantPoolValuesTest.class
                .getField("F_POS_INF").get(null)) == Float.floatToRawIntBits(Float.POSITIVE_INFINITY),
                "+Infinity float bits");
        check(Float.isNaN((Float) ConstantPoolValuesTest.class.getField("F_NAN").get(null)),
                "NaN float constant");
        check(Float.floatToRawIntBits((Float) ConstantPoolValuesTest.class
                .getField("F_SUBNORMAL").get(null)) == 1,
                "smallest positive subnormal float bits == 1");

        // Inspect the constant pool structure itself.
        byte[] self;
        try (InputStream in = ConstantPoolValuesTest.class
                .getResourceAsStream("ConstantPoolValuesTest.class")) {
            self = readAll(in);
        }
        ClassModel cm = ClassFile.of().parse(self);
        ConstantPool cp = cm.constantPool();
        Set<Long> doubleBits = new HashSet<>();
        Set<Integer> floatBits = new HashSet<>();
        boolean suppUtf8 = false;
        int longCount = 0, doubleCount = 0;
        for (PoolEntry e : cp) {
            if (e instanceof LongEntry le) {
                longCount++;
                check(le.width() == 2, "CONSTANT_Long occupies two slots");
                boolean unusable = false;
                try {
                    cp.entryByIndex(le.index() + 1);
                } catch (ConstantPoolException ex) {
                    unusable = true;
                }
                check(unusable, "slot after CONSTANT_Long is unusable");
            } else if (e instanceof DoubleEntry de) {
                doubleCount++;
                doubleBits.add(Double.doubleToRawLongBits(de.doubleValue()));
                check(de.width() == 2, "CONSTANT_Double occupies two slots");
                boolean unusable = false;
                try {
                    cp.entryByIndex(de.index() + 1);
                } catch (ConstantPoolException ex) {
                    unusable = true;
                }
                check(unusable, "slot after CONSTANT_Double is unusable");
            } else if (e instanceof FloatEntry fe) {
                floatBits.add(Float.floatToRawIntBits(fe.floatValue()));
            } else if (e instanceof Utf8Entry ue && ue.stringValue().equals("\ud83d\ude00")) {
                suppUtf8 = true;
            }
        }
        check(longCount > 0, "at least one CONSTANT_Long present");
        check(doubleCount > 0, "at least one CONSTANT_Double present");
        check(doubleBits.contains(Double.doubleToRawLongBits(Double.POSITIVE_INFINITY)),
                "CONSTANT_Double +Infinity present");
        check(doubleBits.contains(Double.doubleToRawLongBits(Double.NEGATIVE_INFINITY)),
                "CONSTANT_Double -Infinity present");
        check(doubleBits.contains(Double.doubleToRawLongBits(Double.NaN)),
                "CONSTANT_Double NaN present");
        check(doubleBits.contains(1L), "CONSTANT_Double subnormal bit pattern present");
        check(floatBits.contains(Float.floatToRawIntBits(Float.POSITIVE_INFINITY)),
                "CONSTANT_Float +Infinity present");
        check(floatBits.contains(Float.floatToRawIntBits(Float.NaN)),
                "CONSTANT_Float NaN present");
        check(floatBits.contains(1), "CONSTANT_Float subnormal bit pattern present");
        check(suppUtf8, "Utf8 entry decoding to U+1F600 present");
        check(hasRawMutf8SurrogatePair(self),
                "U+1F600 encoded as six MUTF-8 bytes ED A0 BD ED B8 80");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
