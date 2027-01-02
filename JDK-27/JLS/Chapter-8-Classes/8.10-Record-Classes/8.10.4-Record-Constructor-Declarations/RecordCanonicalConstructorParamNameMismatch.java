/*
 * @test
 * @summary JLS 8.10.4.1: each formal parameter of a normal canonical constructor
 *          must have the same name and declared type as the corresponding record
 *          component.
 * @compile/fail/ref=RecordCanonicalConstructorParamNameMismatch.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordCanonicalConstructorParamNameMismatch.java
 */
record RecordCanonicalConstructorParamNameMismatch(int x) {
    RecordCanonicalConstructorParamNameMismatch(int y) { this.x = y; }   // error: name mismatch
}
