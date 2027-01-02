/*
 * @test
 * @summary JLS 3.3 (Java SE 8): a backslash is eligible to begin a Unicode
 *          escape only if an even number of backslashes contiguously precede
 *          it; with an odd number it is a raw input character. Thus "\\u2122"
 *          denotes the six characters \ u 2 1 2 2, not the trademark sign.
 * @run main UnicodeEscapeBackslashParity
 */

public class UnicodeEscapeBackslashParity {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        // Two backslashes: the first is eligible but not followed by u; the
        // second has one preceding backslash (odd) and is not eligible.
        String s = "\\u2122";
        check(s.length() == 6, "\\u2122 has six characters");
        check(s.equals("\\" + "u2122"), "\\u2122 is backslash u 2 1 2 2");
        check(s.charAt(0) == '\\' && s.charAt(1) == 'u' && s.charAt(5) == '2',
                "\\u2122 character layout");

        // Three backslashes before u005a: the third backslash has two
        // preceding backslashes (even), so it begins the escape \u005a = Z;
        // the first two form the escape sequence \\ in the string literal.
        String t = "\\\u005a";
        check(t.length() == 2, "\\\\\\u005a has two characters");
        check(t.charAt(0) == '\\' && t.charAt(1) == 'Z',
                "\\\\\\u005a is backslash followed by Z");

        // Four backslashes before u0041: the fourth has three preceding
        // backslashes (odd), so no Unicode escape is formed.
        String u = "\\\\u0041";
        check(u.length() == 7 && u.endsWith("u0041"),
                "\\\\u0041 is two backslashes followed by u0041");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
