/*
 * @test
 * @summary JVMS 2.3: the default value of byte, short, int and long is zero,
 *          of char is '\u0000', of float and double is positive zero, of
 *          boolean is false and of any reference type is null.  Instance
 *          fields, static fields and array elements are all checked.
 * @run main DefaultValuesTest
 */

public class DefaultValuesTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Fields {
        byte b;
        short s;
        int i;
        long l;
        char c;
        float f;
        double d;
        boolean z;
        String ref;
        int[] arr;

        static byte sb;
        static short ss;
        static int si;
        static long sl;
        static char sc;
        static float sf;
        static double sd;
        static boolean sz;
        static String sref;
        static int[] sarr;
    }

    public static void main(String[] args) {
        Fields x = new Fields();

        // Instance fields default values.
        check(x.b == 0, "byte instance field defaults to 0");
        check(x.s == 0, "short instance field defaults to 0");
        check(x.i == 0, "int instance field defaults to 0");
        check(x.l == 0L, "long instance field defaults to 0");
        check(x.c == '\u0000' && x.c == 0, "char instance field defaults to '\\u0000'");
        check(Float.floatToRawIntBits(x.f) == 0 && 1.0f / x.f == Float.POSITIVE_INFINITY,
                "float instance field defaults to positive zero");
        check(Double.doubleToRawLongBits(x.d) == 0L
                && 1.0 / x.d == Double.POSITIVE_INFINITY,
                "double instance field defaults to positive zero");
        check(!x.z, "boolean instance field defaults to false");
        check(x.ref == null && x.arr == null, "reference instance fields default to null");

        // Static fields default values.
        check(Fields.sb == 0 && Fields.ss == 0 && Fields.si == 0 && Fields.sl == 0L,
                "integral static fields default to 0");
        check(Fields.sc == '\u0000', "char static field defaults to '\\u0000'");
        check(Float.floatToRawIntBits(Fields.sf) == 0
                && 1.0f / Fields.sf == Float.POSITIVE_INFINITY,
                "float static field defaults to positive zero");
        check(Double.doubleToRawLongBits(Fields.sd) == 0L
                && 1.0 / Fields.sd == Double.POSITIVE_INFINITY,
                "double static field defaults to positive zero");
        check(!Fields.sz, "boolean static field defaults to false");
        check(Fields.sref == null && Fields.sarr == null, "reference static fields default to null");

        // Array elements default values.
        byte[] ba = new byte[1];
        short[] sa = new short[1];
        int[] ia = new int[1];
        long[] la = new long[1];
        char[] ca = new char[1];
        float[] fa = new float[1];
        double[] da = new double[1];
        boolean[] za = new boolean[1];
        String[] ra = new String[1];
        check(ba[0] == 0, "byte array element defaults to 0");
        check(sa[0] == 0, "short array element defaults to 0");
        check(ia[0] == 0, "int array element defaults to 0");
        check(la[0] == 0L, "long array element defaults to 0");
        check(ca[0] == '\u0000', "char array element defaults to '\\u0000'");
        check(Float.floatToRawIntBits(fa[0]) == 0
                && 1.0f / fa[0] == Float.POSITIVE_INFINITY,
                "float array element defaults to positive zero");
        check(Double.doubleToRawLongBits(da[0]) == 0L
                && 1.0 / da[0] == Double.POSITIVE_INFINITY,
                "double array element defaults to positive zero");
        check(!za[0], "boolean array element defaults to false");
        check(ra[0] == null, "reference array element defaults to null");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
