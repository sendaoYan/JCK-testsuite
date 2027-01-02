/*
 * @test
 * @summary JLS 5.1.7 (Java SE 8): the eight boxing conversions produce
 *          wrappers whose xxxValue() equals the primitive; float/double NaN
 *          boxes to a wrapper whose isNaN() is true; boxing an int literal in
 *          -128..127, a char literal in '\u0000'..'\u007f', or true/false
 *          yields identical references (a == b).
 * @run main BoxingConversionDetails
 */

public class BoxingConversionDetails {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static float ff(float f) { return f; }
    static double dd(double d) { return d; }

    public static void main(String[] args) {
        // The eight boxing conversions and their unboxing round trip.
        Boolean bo = true;
        check(bo.booleanValue() == true, "boolean -> Boolean");
        Byte by = (byte) 5;
        check(by.byteValue() == 5, "byte -> Byte");
        Short sh = (short) 6;
        check(sh.shortValue() == 6, "short -> Short");
        Character ch = 'x';
        check(ch.charValue() == 'x', "char -> Character");
        Integer in = 7;
        check(in.intValue() == 7, "int -> Integer");
        Long lo = 8L;
        check(lo.longValue() == 8L, "long -> Long");
        Float fl = 1.5f;
        check(fl.floatValue() == 1.5f, "float -> Float");
        Double db = 2.5;
        check(db.doubleValue() == 2.5, "double -> Double");

        // NaN boxes to a wrapper whose isNaN() is true.
        Float fn = ff(Float.NaN);
        check(fn.isNaN(), "Float.NaN boxes to NaN");
        Double dn = dd(Double.NaN);
        check(dn.isNaN(), "Double.NaN boxes to NaN");
        Float finf = ff(Float.POSITIVE_INFINITY);
        check(finf.floatValue() == Float.POSITIVE_INFINITY, "Infinity boxes exactly");

        // Identity guarantees: char literals '\u0000'..'\u007f'
        Character c1 = 'a', c2 = 'a';
        check(c1 == c2, "char 'a' boxes to identical instance");
        Character c0 = '\u0000', c0b = '\u0000';
        check(c0 == c0b, "char \\u0000 identity");
        Character c7f = '\u007f', c7fb = '\u007f';
        check(c7f == c7fb, "char \\u007f identity");

        // Identity guarantees: true and false
        Boolean t1 = true, t2 = true;
        check(t1 == t2, "true identity");
        Boolean f1 = false, f2 = false;
        check(f1 == f2, "false identity");

        // Identity guarantees: int literals in -128..127
        Integer i1 = 100, i2 = 100;
        check(i1 == i2, "int literal 100 identity");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
