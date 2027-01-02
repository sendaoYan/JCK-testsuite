/*
 * @test
 * @summary JLS 3.1: all input elements other than comments, identifiers, and
 *          literal contents are formed only from ASCII characters (or Unicode
 *          escapes resulting in ASCII characters); a non-ASCII operator such as
 *          the full-width plus sign is an illegal character.
 * @compile/fail/ref=NonAsciiOperatorIllegal.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NonAsciiOperatorIllegal.java
 */
public class NonAsciiOperatorIllegal {
    int x = 1 ＋ 2;
}
