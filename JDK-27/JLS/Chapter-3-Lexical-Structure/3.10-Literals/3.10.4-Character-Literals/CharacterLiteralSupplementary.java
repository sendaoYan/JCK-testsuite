/*
 * @test
 * @summary JLS 3.10.4: character literals can only represent UTF-16 code
 *          units; it is a compile-time error to attempt to represent a
 *          supplementary character (here U+1D700) in a character literal.
 * @compile/fail/ref=CharacterLiteralSupplementary.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CharacterLiteralSupplementary.java
 */
public class CharacterLiteralSupplementary {
    char c = '𝜀';
}
