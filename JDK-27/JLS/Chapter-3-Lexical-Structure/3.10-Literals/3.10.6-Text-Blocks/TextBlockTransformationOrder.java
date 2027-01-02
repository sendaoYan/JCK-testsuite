/*
 * @test
 * @summary JLS 3.10.6 (Example 3.10.6-3): escape sequences are interpreted
 *          last, so \r in a CRLF-terminated source file does not affect line
 *          terminator normalization, and \t does not affect incidental white
 *          space removal.
 * @run main TextBlockTransformationOrder
 */
public class TextBlockTransformationOrder {
    static void check(String actual, String expected, String what) {
        if (!expected.equals(actual)) {
            throw new AssertionError(what + ": expected " + expected.length()
                    + " chars, got " + actual.length());
        }
    }

    public static void main(String[] args) {
        String html = """
<html>\r
<body>\r
""";
        check(html, "<html>\r\n<body>\r\n", "\\r does not affect normalization");

        String tabbed = """
            a\t
            b
            """;
        check(tabbed, "a\t\nb\n", "\\t does not affect incidental white space");
        System.out.println("PASS");
    }
}
