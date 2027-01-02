/*
 * @test
 * @summary JLS 3.4 (Java SE 8): the two-character sequence CRLF is a single
 *          line terminator, and it terminates an end-of-line (//) comment.
 * @run main CRLFLineTerminator
 */

public class CRLFLineTerminator {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    static int currentLine() {
        return new Throwable().getStackTrace()[1].getLineNumber();
    }

    public static void main(String[] args) {
        int x = 1; // this comment ends at the CRLF line terminator
        int y = 2;
        check(x == 1, "x");
        check(y == 2, "y");
        // Consecutive physical lines separated by CRLF must have consecutive
        // line numbers: CRLF counts as a single line terminator, not two.
        int line1 = currentLine();
        int line2 = currentLine();
        check(line2 - line1 == 1, "CRLF counts as a single line terminator");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
