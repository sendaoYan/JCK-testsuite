/*
 * @test
 * @summary JLS 15.18.1: string conversion of primitives (Example 15.18.1-1,
 *          with the note that the actual JDK 27 value of Math.sqrt(2) is
 *          1.4142135623730951, not the 1.4142135623730952 printed in the
 *          published example), of Infinity/NaN/-0.0/1e300, creation of a new
 *          String at run time unless the expression is a constant expression,
 *          and left-associativity of +.
 * @run main StringConversionExamples
 */

public class StringConversionExamples {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static String id(String s) { return s; }

    public static void main(String[] args) {
        String root = "The square root of 2 is " + Math.sqrt(2);
        check(root.equals("The square root of 2 is 1.4142135623730951"),
                "string conversion of Math.sqrt(2) matches Double.toString");
        check(root.equals("The square root of 2 is " + Double.toString(Math.sqrt(2))),
                "concatenation uses string conversion");

        check(("" + Double.POSITIVE_INFINITY).equals("Infinity"), "Infinity");
        check(("" + Double.NaN).equals("NaN"), "NaN");
        check(("" + -0.0).equals("-0.0"), "-0.0");
        check(("" + 1e300).equals("1.0E300"), "1.0E300");

        String v = id("a");
        check((v + "b") != "ab", "run-time concatenation creates a new String");
        check(("a" + "b") == "ab", "constant concatenation is interned");
        check((v + "b").equals("ab"), "run-time concatenation has equal contents");

        check((1 + 2 + " fiddlers").equals("3 fiddlers"), "1 + 2 + \" fiddlers\"");
        check(("fiddlers " + 1 + 2).equals("fiddlers 12"), "\"fiddlers \" + 1 + 2");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
