/*
 * @test
 * @summary JVMS 3.8 / JLS 15.18.1: string concatenation converts each operand to
 *          a String (null becomes "null", primitives are widened) and appends
 *          the pieces in order. The compiler may implement + with
 *          StringBuilder.append (Java 8) or an invokedynamic bootstrap (Java
 *          9+), but the observable result is the same.
 * @run main StringConcatenationStringBuilder
 */

public class StringConcatenationStringBuilder {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    // Route operands through method calls so the concatenation is performed at
    // run time instead of being constant-folded by javac.
    static int fi(int x) { return x; }
    static long fl(long x) { return x; }
    static double fd(double x) { return x; }
    static char fc(char c) { return c; }
    static boolean fb(boolean b) { return b; }
    static String fs(String s) { return s; }

    public static void main(String[] args) {
        check("x1".equals("x" + fi(1)), "int operand appends its decimal form");
        check("xtrue".equals("x" + fb(true)), "boolean operand appends true/false");
        check("xc".equals("x" + fc('c')), "char operand appends the character");
        check("x1".equals("x" + fl(1L)), "long operand appends its decimal form");
        check("x1.5".equals("x" + fd(1.5)), "double operand appends its decimal form");
        check("12".equals(fs("1") + fs("2")), "string operands concatenate");
        check("value=null".equals("value=" + (Object) null), "null operand becomes \"null\"");
        check("value=abc".equals("value=" + fs("abc")), "object operand uses toString()");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
