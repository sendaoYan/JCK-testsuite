/*
 * @test
 * @summary JLS 3.3 + 3.4: a Unicode escape \u000d is translated to a raw
 *          carriage return in the first lexical translation step, before
 *          comments are recognized. The raw CR is a line terminator, so it
 *          terminates the // comment and the following text is code.
 * @run main UnicodeEscapeCRLineTerminator
 */
public class UnicodeEscapeCRLineTerminator {
    public static void main(String[] args) {
        int x = 1; // comment \u000d int y = 2;
        if (x != 1) throw new AssertionError("x");
        // The escaped CR ended the comment, so y was declared as code.
        if (y != 2) throw new AssertionError("y");
        System.out.println("PASS");
    }
}
