/*
 * @test
 * @summary JLS 3.10.6 (Examples 3.10.6-2 and 3.10.6-3): three consecutive
 *          double quote characters not intended as the closing delimiter need at
 *          least one escaped; Story1, Story3, and Code compile and have the
 *          specified values.
 * @run main TextBlockEscapedDelimiterExamples
 */
public class TextBlockEscapedDelimiterExamples {
    static void check(String actual, String expected, String what) {
        if (!expected.equals(actual)) {
            throw new AssertionError(what + ": expected " + expected.length()
                    + " chars, got " + actual.length());
        }
    }

    public static void main(String[] args) {
        // Story1: double quotes are represented directly, closing delimiter on
        // its own line.
        String story1 = """
            "When I use a word," Humpty Dumpty said,
            in rather a scornful tone, "it means just what I
            choose it to mean - neither more nor less."
            "The question is," said Alice, "whether you
            can make words mean so many different things."
            "The question is," said Humpty Dumpty,
            "which is to be master - that's all."
        """;
        check(story1,
                "    \"When I use a word,\" Humpty Dumpty said,\n"
                + "    in rather a scornful tone, \"it means just what I\n"
                + "    choose it to mean - neither more nor less.\"\n"
                + "    \"The question is,\" said Alice, \"whether you\n"
                + "    can make words mean so many different things.\"\n"
                + "    \"The question is,\" said Humpty Dumpty,\n"
                + "    \"which is to be master - that's all.\"\n",
                "Story1");

        // Story3: escaping the final double quote of the content allows the
        // closing delimiter to be placed on the last content line.
        String story3 = """
            "When I use a word," Humpty Dumpty said,
            in rather a scornful tone, "it means just what I
            choose it to mean - neither more nor less."
            "The question is," said Alice, "whether you
            can make words mean so many different things."
            "The question is," said Humpty Dumpty,
            "which is to be master - that's all.\"""";
        check(story3,
                "\"When I use a word,\" Humpty Dumpty said,\n"
                + "in rather a scornful tone, \"it means just what I\n"
                + "choose it to mean - neither more nor less.\"\n"
                + "\"The question is,\" said Alice, \"whether you\n"
                + "can make words mean so many different things.\"\n"
                + "\"The question is,\" said Humpty Dumpty,\n"
                + "\"which is to be master - that's all.\"",
                "Story3");

        // Code: a text block denoting another text block escapes the first
        // double quote of the embedded opening and closing delimiters.
        String text = """
            The quick brown fox jumps over the lazy dog
        """;
        String code =
            """
            String text = \"""
                The quick brown fox jumps over the lazy dog
            \""";
            """;
        check(text,
                "    The quick brown fox jumps over the lazy dog\n",
                "text");
        check(code,
                "String text = \"\"\"\n"
                + "    The quick brown fox jumps over the lazy dog\n"
                + "\"\"\";\n",
                "Code");

        System.out.println("PASS");
    }
}
