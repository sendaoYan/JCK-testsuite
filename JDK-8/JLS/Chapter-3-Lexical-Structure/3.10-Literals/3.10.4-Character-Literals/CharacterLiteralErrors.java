/*
 * @test
 * @summary JLS 3.10.4 (Java SE 8): a character literal must contain exactly one
 *          character (a SingleCharacter or an EscapeSequence); the empty
 *          literal and a two-character literal are compile-time errors.
 * @compile/fail/ref=CharacterLiteralErrors.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CharacterLiteralErrors.java
 */

public class CharacterLiteralErrors {
    char empty = '';
    char twoChars = 'ab';
}
