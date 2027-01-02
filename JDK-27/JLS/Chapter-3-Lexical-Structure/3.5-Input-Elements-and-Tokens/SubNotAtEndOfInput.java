/*
 * @test
 * @summary JLS 3.5: the ASCII SUB character is ignored only if it is the last
 *          character in the escaped input stream; a SUB character anywhere else
 *          is an illegal character.
 * @compile/fail/ref=SubNotAtEndOfInput.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SubNotAtEndOfInput.java
 */
public class SubNotAtEndOfInput {
    int b = 2;
}
