/*
 * @test
 * @summary JLS 3.10.4: because Unicode escapes are processed very early, it is
 *          not possible to write '\u0027' for a character literal containing an
 *          apostrophe; the escape is translated to ' before tokenization, so
 *          the literal is not valid.
 * @compile/fail/ref=CharacterLiteralUnicodeApostrophe.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CharacterLiteralUnicodeApostrophe.java
 */
public class CharacterLiteralUnicodeApostrophe {
    char q = '\u0027';
}
