/*
 * @test
 * @summary JVMS 6.5: bastore on byte[] truncates to the low 8 bits (300 -> 44)
 *          and on boolean[] keeps value & 1 (7 -> 1); castore/sastore truncate
 *          to 16 bits; newarray supports all eight atype codes with default
 *          initialization; multianewarray with a zero count does not allocate
 *          subsequent dimensions (and a later negative count still throws
 *          NegativeArraySizeException per JVMS 6.5), a dimensions operand
 *          smaller than the array dimensionality allocates only the first
 *          dimensions, and aastore/aaload throw NPE/AIOOBE.  anewarray
 *          count<0 throws NegativeArraySizeException, count=0 yields a
 *          length-0 array, elements start null, and missing/inaccessible
 *          element classes throw NoClassDefFoundError/IllegalAccessError.
 * @compile ArrayCreationOps.jasm
 * @run main ArrayCreationOpsTest
 */

public class ArrayCreationOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Throwing { void run() throws Throwable; }

    static Throwable caught(Throwing r) {
        try {
            r.run();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) throws Throwable {
        byte[] b = new byte[1];
        ArrayCreationOps.bastoreInt(b, 0, 300);
        check(b[0] == 44, "bastore byte[] 300 -> 44");
        check(ArrayCreationOps.baloadInt(b, 0) == 44, "baload reads 44");
        ArrayCreationOps.bastoreInt(b, 0, -1);
        check(ArrayCreationOps.baloadInt(b, 0) == -1, "bastore -1 sign-extends on baload");

        boolean[] z = new boolean[1];
        ArrayCreationOps.bastoreBool(z, 0, 7);
        check(z[0] && ArrayCreationOps.baloadBool(z, 0) == 1, "bastore boolean[] 7 -> 1");
        ArrayCreationOps.bastoreBool(z, 0, 6);
        check(!z[0] && ArrayCreationOps.baloadBool(z, 0) == 0, "bastore boolean[] 6 -> 0");

        char[] c = new char[1];
        ArrayCreationOps.castoreInt(c, 0, 0x10041);
        check(c[0] == 'A' && ArrayCreationOps.caloadInt(c, 0) == 'A', "castore truncates to char");
        ArrayCreationOps.castoreInt(c, 0, -1);
        check(ArrayCreationOps.caloadInt(c, 0) == 0xFFFF, "castore -1 -> 0xFFFF");

        short[] s = new short[1];
        ArrayCreationOps.sastoreInt(s, 0, 0x10002);
        check(s[0] == 2 && ArrayCreationOps.saloadInt(s, 0) == 2, "sastore truncates to short");
        ArrayCreationOps.sastoreInt(s, 0, -1);
        check(ArrayCreationOps.saloadInt(s, 0) == -1, "sastore -1");

        boolean[] za = ArrayCreationOps.newBoolean(3);
        check(za.length == 3 && !za[0] && !za[1] && !za[2], "newarray boolean default false");
        char[] ca = ArrayCreationOps.newChar(3);
        check(ca.length == 3 && ca[0] == '\u0000' && ca[2] == '\u0000', "newarray char default NUL");
        float[] fa = ArrayCreationOps.newFloat(3);
        check(fa.length == 3 && fa[0] == 0.0f && fa[2] == 0.0f
              && Float.floatToRawIntBits(fa[0]) == 0, "newarray float default +0.0f");
        double[] da = ArrayCreationOps.newDouble(3);
        check(da.length == 3 && da[0] == 0.0d && da[2] == 0.0d
              && Double.doubleToRawLongBits(da[0]) == 0L, "newarray double default +0.0d");
        byte[] ba = ArrayCreationOps.newByte(3);
        check(ba.length == 3 && ba[0] == 0 && ba[2] == 0, "newarray byte default 0");
        short[] sa = ArrayCreationOps.newShort(3);
        check(sa.length == 3 && sa[0] == 0 && sa[2] == 0, "newarray short default 0");
        int[] ia = ArrayCreationOps.newInt(3);
        check(ia.length == 3 && ia[0] == 0 && ia[2] == 0, "newarray int default 0");
        long[] la = ArrayCreationOps.newLong(3);
        check(la.length == 3 && la[0] == 0L && la[2] == 0L, "newarray long default 0L");

        int[][] m = ArrayCreationOps.new2D(2, 3);
        check(m.length == 2 && m[0].length == 3 && m[1].length == 3, "multianewarray [[I dims 2");

        // count2 = 0: no subsequent dimensions are allocated.  (The JVMS 6.5
        // run-time rule still throws NegativeArraySizeException if any count,
        // even a later one, is negative.)
        int[][][][] a = ArrayCreationOps.new4D(2, 0, 3);
        check(a.length == 2, "new4D outer length 2");
        check(a[0] != null && a[0].length == 0, "count2=0 allocates a zero-length subarray");
        check(a[1] != null && a[1].length == 0, "second outer element is zero-length too");
        int[][][][] big = ArrayCreationOps.new4D(2, 0, Integer.MAX_VALUE);
        check(big.length == 2 && big[0].length == 0, "zero count stops later huge dimension");
        Throwable t = caught(() -> ArrayCreationOps.new4D(2, 0, -1));
        check(t instanceof NegativeArraySizeException,
              "negative later dimension still throws NAS per JVMS 6.5, got " + t);

        // dimensions=2 on a [[[I type creates only the first two dimensions;
        // the third-dimension components remain null.
        int[][][] partial = ArrayCreationOps.new3DTwoDims(2, 3);
        check(partial.length == 2 && partial[0].length == 3 && partial[1].length == 3,
              "multianewarray dimensions < array dimensionality allocates prefix dims");
        check(partial[0][0] == null && partial[1][2] == null,
              "unallocated final dimension components are null");

        t = caught(() -> ArrayCreationOps.aastoreNull("x"));
        check(t instanceof NullPointerException, "aastore null array -> NPE, got " + t);

        String[] refs = new String[1];
        t = caught(() -> ArrayCreationOps.aaloadAt(refs, 1));
        check(t instanceof ArrayIndexOutOfBoundsException, "aaload out of bounds -> AIOOBE, got " + t);
        t = caught(() -> ArrayCreationOps.aaloadAt(null, 0));
        check(t instanceof NullPointerException, "aaload null array -> NPE, got " + t);


        // anewarray count < 0 and count == 0; elements initialized to null
        t = caught(() -> ArrayCreationOps.anewZero(-1));
        check(t instanceof NegativeArraySizeException, "anewarray negative count -> NAS, got " + t);
        String[] zero = ArrayCreationOps.anewZero(0);
        check(zero != null && zero.length == 0, "anewarray count 0 gives length 0");
        String[] three = ArrayCreationOps.anewZero(3);
        check(three.length == 3 && three[0] == null && three[1] == null && three[2] == null,
              "anewarray elements initialized to null");

        // missing / inaccessible element classes
        t = caught(() -> ArrayCreationOps.anewMissing(3));
        check(t instanceof NoClassDefFoundError, "anewarray missing element -> NoClassDefFoundError, got " + t);
        t = caught(() -> ArrayCreationOps.multiMissing(2, 2));
        check(t instanceof NoClassDefFoundError, "multianewarray missing element -> NoClassDefFoundError, got " + t);
        t = caught(() -> ArrayCreationOps.anewSecret(3));
        check(t instanceof IllegalAccessError, "anewarray inaccessible element -> IllegalAccessError, got " + t);
        t = caught(() -> ArrayCreationOps.multiSecret(2, 2));
        check(t instanceof IllegalAccessError, "multianewarray inaccessible element -> IllegalAccessError, got " + t);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
