/*
 * @test
 * @summary JLS 3.1 (Java SE 8): except for comments, identifiers, and the
 *          contents of character and string literals, all input elements are
 *          formed only from ASCII characters (or Unicode escapes producing
 *          ASCII characters); a non-ASCII operator such as the full-width
 *          plus sign is an illegal character.
 * @compile/fail/ref=NonAsciiOperatorIllegal.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NonAsciiOperatorIllegal.java
 */
public class NonAsciiOperatorIllegal {
    int x = 1 ＋ 2;
}
