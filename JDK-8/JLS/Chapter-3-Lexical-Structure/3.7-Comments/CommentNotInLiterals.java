/*
 * @test
 * @summary JLS 3.7 (Java SE 8): the lexical grammar implies that comments do
 *          not occur within character literals or string literals; /* and //
 *          inside a string literal are ordinary characters.
 * @run main CommentNotInLiterals
 */

public class CommentNotInLiterals {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        String s = "/* not a comment */ // x";
        check(s.length() == 24, "string literal keeps comment-like text");
        check(s.equals("/* not a comment */ // x"), "string literal value");
        char c = '/';
        check(c == '/', "char literal slash");
        String quote = "/*";
        check(quote.length() == 2, "unterminated comment-like text in literal");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
