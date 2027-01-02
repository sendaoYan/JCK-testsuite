/*
 * @test
 * @summary JLS 3.9: the sequence non-sealedclass is not immediately followed
 *          by a non-JavaLetterOrDigit, so non-sealed is not recognized as a
 *          contextual keyword; it is tokenized as non, -, sealedclass and the
 *          class declaration is invalid.
 * @compile/fail/ref=ClassNonSealedNoSpace.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassNonSealedNoSpace.java
 */
public class ClassNonSealedNoSpace {
}
class non-sealedclass {}
