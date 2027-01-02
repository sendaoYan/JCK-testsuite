/*
 * @test
 * @summary JLS 10.9 (Java SE 8): neither a String nor an array of char is
 *          terminated by '\u0000'; the NUL character is an ordinary element.
 * @run main CharArrayNotNulTerminated
 */

public class CharArrayNotNulTerminated {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        String s = "a\u0000b";
        check(s.length() == 3, "String length includes NUL: " + s.length());
        check(s.charAt(1) == '\u0000', "String char at 1 is NUL");

        char[] c = { 'a', '\u0000', 'b' };
        check(c.length == 3, "char[] length includes NUL: " + c.length);
        check(c[1] == '\u0000', "char[] element 1 is NUL");
        check(String.valueOf(c).equals(s), "char[] and String have the same 3-char sequence");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
