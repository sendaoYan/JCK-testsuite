/*
 * @test
 * @summary JLS 8.10.3: an explicitly declared accessor method must have no
 *          throws clause.
 * @compile/fail/ref=RecordAccessorThrows.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordAccessorThrows.java
 */
record RecordAccessorThrows(int x) {
    public int x() throws Exception { return x; }   // error: invalid accessor method
}
