/*
 * @test
 * @summary JLS 3.10.5: because Unicode escapes are processed very early, it is
 *          not possible to write the Unicode escape for a double quote inside a
 *          string literal to represent a quotation mark; it is translated to "
 *          before tokenization, producing three consecutive quotes.
 * @compile/fail/ref=StringLiteralUnicodeDoubleQuote.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StringLiteralUnicodeDoubleQuote.java
 */
public class StringLiteralUnicodeDoubleQuote {
    String s = "\u0022";
}
