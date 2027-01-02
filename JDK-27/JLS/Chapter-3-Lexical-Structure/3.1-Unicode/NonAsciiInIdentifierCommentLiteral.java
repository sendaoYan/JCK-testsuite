/*
 * @test
 * @summary JLS 3.1: except for comments, identifiers, and the contents of
 *          character literals, string literals, and text blocks, all input
 *          elements are formed only from ASCII characters; non-ASCII characters
 *          are permitted inside identifiers, comments, and literal contents.
 * @run main NonAsciiInIdentifierCommentLiteral
 */

public class NonAsciiInIdentifierCommentLiteral {
    public static void main(String[] args) {
        // A full-width Latin letter is a Java letter and may be an identifier.
        int ｘ = 1; // full-width comment ＋
        char c = '＋';
        String s = "＋";
        if (ｘ != 1) throw new AssertionError("full-width identifier");
        if (c != 0xFF0B) throw new AssertionError("full-width char literal");
        if (!s.equals(String.valueOf(c))) throw new AssertionError("full-width string literal");
        System.out.println("PASS");
    }
}
