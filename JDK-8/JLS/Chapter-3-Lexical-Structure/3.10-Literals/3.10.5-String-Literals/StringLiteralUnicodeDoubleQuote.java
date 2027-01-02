/*
 * @test
 * @summary JLS 3.10.5 (Java SE 8): because Unicode escapes are processed very
 *          early, it is not possible to write "\u0022" for a string literal
 *          containing a double quotation mark; the escape becomes a raw quote
 *          before tokenization and leaves the string literal unterminated.
 * @compile/fail/ref=StringLiteralUnicodeDoubleQuote.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StringLiteralUnicodeDoubleQuote.java
 */
public class StringLiteralUnicodeDoubleQuote {
    String s = "\u0022";
}
