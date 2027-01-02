/*
 * @test
 * @summary JLS 3.6: white space is only the ASCII SP, HT, and FF characters
 *          and line terminators; a no-break space (U+00A0) is not white space
 *          and cannot separate tokens.
 * @compile/fail/ref=NonBreakingSpaceNotWhiteSpace.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NonBreakingSpaceNotWhiteSpace.java
 */
public class NonBreakingSpaceNotWhiteSpace {
    int y = 2;
}
