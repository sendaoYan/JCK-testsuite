/*
 * @test
 * @summary JLS 8.10.3: an explicitly declared accessor method must not be
 *          generic.
 * @compile/fail/ref=RecordAccessorGeneric.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordAccessorGeneric.java
 */
record RecordAccessorGeneric(int x) {
    public <T> T x() { return null; }   // error: invalid accessor method, must not be generic
}
