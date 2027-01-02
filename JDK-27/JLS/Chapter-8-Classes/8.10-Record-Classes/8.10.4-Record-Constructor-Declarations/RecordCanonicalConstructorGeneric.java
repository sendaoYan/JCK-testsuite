/*
 * @test
 * @summary JLS 8.10.4.1: a canonical constructor must not be generic; a generic
 *          constructor does not qualify as canonical and therefore must contain
 *          an alternate constructor invocation.
 * @compile/fail/ref=RecordCanonicalConstructorGeneric.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordCanonicalConstructorGeneric.java
 */
record RecordCanonicalConstructorGeneric(int x) {
    <T> RecordCanonicalConstructorGeneric(T t) { this.x = 1; }   // error: non-canonical, no invocation
}
