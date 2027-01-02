/*
 * @test
 * @summary JLS 3.3 (Java SE 8): if an eligible backslash is followed by u
 *          (or more than one u) and the last u is not followed by four
 *          hexadecimal digits, a compile-time error occurs.
 * @compile/fail/ref=IncompleteUnicodeEscape.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IncompleteUnicodeEscape.java
 */
public class IncompleteUnicodeEscape {
    String s = "\u12";
}
