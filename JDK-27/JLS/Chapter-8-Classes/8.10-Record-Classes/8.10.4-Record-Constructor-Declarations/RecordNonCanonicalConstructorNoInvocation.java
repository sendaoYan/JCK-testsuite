/*
 * @test
 * @summary JLS 8.10.4: the body of every non-canonical constructor in a record
 *          declaration must contain an alternate constructor invocation, or a
 *          compile-time error occurs.
 * @compile/fail/ref=RecordNonCanonicalConstructorNoInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordNonCanonicalConstructorNoInvocation.java
 */
record RecordNonCanonicalConstructorNoInvocation(int x) {
    RecordNonCanonicalConstructorNoInvocation() {}   // error: must invoke another constructor
}
