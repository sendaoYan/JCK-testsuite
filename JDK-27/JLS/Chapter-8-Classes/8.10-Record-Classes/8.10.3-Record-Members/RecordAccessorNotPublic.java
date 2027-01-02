/*
 * @test
 * @summary JLS 8.10.3: an explicitly declared accessor method must be a public
 *          instance method.
 * @compile/fail/ref=RecordAccessorNotPublic.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordAccessorNotPublic.java
 */
record RecordAccessorNotPublic(int x) {
    private int x() { return x; }   // error: invalid accessor method, must be public
}
