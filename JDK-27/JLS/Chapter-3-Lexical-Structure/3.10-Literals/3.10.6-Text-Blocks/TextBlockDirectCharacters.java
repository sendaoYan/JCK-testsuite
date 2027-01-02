/*
 * @test
 * @summary JLS 3.10.6 (Example 3.10.6-1): the newline and double quote
 *          characters may be represented directly in a text block; greeting,
 *          salutation, quote, and backslash examples have the specified values.
 * @run main TextBlockDirectCharacters
 */
public class TextBlockDirectCharacters {
    static void check(String actual, String expected, String what) {
        if (!expected.equals(actual)) {
            throw new AssertionError(what + ": expected " + expected.length()
                    + " chars, got " + actual.length());
        }
    }

    public static void main(String[] args) {
        // The ten characters H i , SP " B o b " LF
        String greeting = """
                          Hi, "Bob"
                          """;
        check(greeting, "Hi, \"Bob\"\n", "greeting");

        // The eleven characters H i , LF SP " B o b " LF
        String salutation = """
                            Hi,
                             "Bob"
                            """;
        check(salutation, "Hi,\n \"Bob\"\n", "salutation");

        // The two characters " LF
        String quote = """
                       "
                       """;
        check(quote, "\"\n", "quote");

        // The two characters \ LF
        String backslash = """
                           \\
                           """;
        check(backslash, "\\\n", "backslash");

        System.out.println("PASS");
    }
}
