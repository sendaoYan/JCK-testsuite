/*
 * @test
 * @summary JLS 8.10.3: the return type of an explicitly declared accessor
 *          method must be the same as the declared type of the record
 *          component.
 * @compile/fail/ref=RecordAccessorWrongReturnType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordAccessorWrongReturnType.java
 */
record RecordAccessorWrongReturnType(int x) {
    public long x() { return x; }   // error: invalid accessor method, return type mismatch
}
