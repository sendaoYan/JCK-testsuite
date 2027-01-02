/*
 * @test
 * @summary JLS 8.10.4.1: the declaration of a normal canonical constructor must
 *          not have a throws clause.
 * @compile/fail/ref=RecordCanonicalConstructorThrows.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordCanonicalConstructorThrows.java
 */
record RecordCanonicalConstructorThrows(int x) {
    RecordCanonicalConstructorThrows(int x) throws Exception { this.x = x; }   // error: throws not allowed
}
