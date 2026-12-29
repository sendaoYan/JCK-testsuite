/*
 * @test
 * @summary JLS 8.4.1 (Java SE 8): every declaration of a formal parameter must include an
 *          Identifier.
 * @compile/fail/ref=FormalParameterMissingIdentifier.out -XDrawDiagnostics FormalParameterMissingIdentifier.java
 */
class FormalParameterMissingIdentifier {
    void m(int) { }   // error: <identifier> expected
}
