/*
 * @test
 * @summary JLS 12.5 (Java SE 8): execution of a string concatenation operator + that is
 *          not part of a constant expression always creates a new String object to
 *          represent the result.
 * @run main StringConcatImplicitCreation
 */

public class StringConcatImplicitCreation {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) throws Exception {
        // s is not a constant variable, so s + "y" is not a constant expression.
        String s = "x";
        String r1 = s + "y";
        String r2 = s + "y";
        check("xy".equals(r1) && "xy".equals(r2), "concatenation results have the expected content");
        check(r1 != r2, "each evaluation of a non-constant concatenation creates a new String object");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
