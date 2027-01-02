/*
 * @test
 * @summary JLS 5.1.7: boxing the result of a constant expression guarantees
 *          reference identity (a == b) for boolean, char in \u0000..\u007f, and
 *          integers in -128..127 for byte, short, int, and long; boxing NaN
 *          yields a wrapper whose isNaN() is true.
 * @run main BoxingConstantIdentity
 */

public class BoxingConstantIdentity {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Byte a = 12, b = 12;
        Short c = 12, d = 12;
        Long e = 127L, f = 127L;
        Character g = (char) 0x7f, h = (char) 0x7f;
        Integer i = -128, j = -128;
        Boolean t1 = true, t2 = true;

        check(a == b, "Byte 12 identical");
        check(c == d, "Short 12 identical");
        check(e == f, "Long 127 identical");
        check(g == h, "Character 0x7f identical");
        check(i == j, "Integer -128 identical");
        check(t1 == t2, "Boolean true identical");

        Float fn = Float.NaN;
        check(fn.isNaN(), "boxed Float NaN is NaN");
        Double dn = Double.NaN;
        check(dn.isNaN(), "boxed Double NaN is NaN");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
