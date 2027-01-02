/*
 * @test
 * @summary JLS 3.3: a Unicode escape \u000a is translated to a raw linefeed in
 *          the first lexical translation step, before comments are recognized.
 *          The LF terminates the // comment and the following text is code.
 * @run main UnicodeEscapeLineTerminator
 */
public class UnicodeEscapeLineTerminator {
    public static void main(String[] args) {
        int x = 1; // comment \u000a int y = 2;
        if (x != 1) throw new AssertionError("x");
        // The escaped LF ended the comment, so y was declared as code.
        if (y != 2) throw new AssertionError("y");
        System.out.println("PASS");
    }
}
