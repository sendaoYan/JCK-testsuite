/*
 * @test
 * @summary JLS 15.18.1 (Java SE 8): the result of string concatenation is a
 *          newly created String object unless the expression is a constant
 *          expression; a constant String expression is interned.
 * @run main StringConcatenationNewObject
 */

public class StringConcatenationNewObject {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        String s = "a";
        check(("b" + s) != ("b" + s), "non-constant concatenation yields a new String each time");
        check(("b" + s).equals("b" + s), "both new Strings have the same contents");
        check(("b" + "a") == "ba", "constant String concatenation is interned");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
