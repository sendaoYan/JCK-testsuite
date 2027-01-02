/*
 * @test
 * @summary JLS 3.3: the raw input \\u005a is Z in a string literal denotes the
 *          characters backslash u 0 0 5 a Z; adjacent Unicode escapes \u005c\u005c
 *          translate to two raw backslashes, and a character produced by a
 *          Unicode escape does not participate in further Unicode escapes.
 * @run main UnicodeEscapeRawExamples
 */
public class UnicodeEscapeRawExamples {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        // The second backslash is ineligible to start a Unicode escape because
        // it follows an odd number of contiguous backslashes, so the content is
        // the eleven characters \ u 0 0 5 a SP i s SP Z.
        String s = "\\u005a is Z";
        check(s.length() == 11, "\\u005a is Z length is 11");
        check(s.charAt(0) == '\\', "starts with backslash");
        check(s.charAt(1) == 'u', "second character is u");
        check(s.charAt(5) == 'a', "fifth character is a");
        check(s.charAt(10) == 'Z', "final character is Z");
        check(s.equals("\\" + "u005a is Z"), "value is \\u005a is Z");

        // \u005c\u005c translates to two raw backslashes; as the content of a
        // string literal they form the escape sequence \\ denoting one
        // backslash. If the second escape were not translated, the content
        // would be \u005c and would be an illegal escape sequence.
        String one = "\u005c\u005c";
        check(one.length() == 1, "two backslash escapes form one escape sequence");
        check(one.charAt(0) == '\\', "value is a single backslash");

        // Four adjacent escapes translate to four raw backslashes, i.e. two
        // backslash characters in the string value.
        String two = "\u005c\u005c\u005c\u005c";
        check(two.length() == 2, "four backslash escapes form two backslashes");
        check(two.charAt(0) == '\\' && two.charAt(1) == '\\', "both characters are backslash");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
