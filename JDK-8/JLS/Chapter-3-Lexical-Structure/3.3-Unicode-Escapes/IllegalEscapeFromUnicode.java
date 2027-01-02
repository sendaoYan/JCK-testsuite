/*
 * @test
 * @summary JLS 3.3 (Java SE 8): the character produced by a Unicode escape
 *          does not participate in further Unicode escapes. The raw input
 *          \u005c + u005a produces a backslash followed by the raw characters
 *          u005a; inside a string literal that is an illegal escape sequence
 *          (JLS 3.10.6), not the character Z.
 * @compile/fail/ref=IllegalEscapeFromUnicode.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IllegalEscapeFromUnicode.java
 */

public class IllegalEscapeFromUnicode {
    String s = "\u005cu005a";
}
