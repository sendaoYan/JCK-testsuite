/*
 * @test
 * @summary JLS 8.10.3: an annotation propagated from a record component to an
 *          implicitly declared accessor must result in a legally annotated
 *          method; the SafeVarargs annotation on a fixed arity component is a
 *          compile-time error.
 * @compile/fail/ref=RecordComponentSafeVarargs.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordComponentSafeVarargs.java
 */
record BadRecord(@SafeVarargs int x) {}   // error: @SafeVarargs not applicable to accessor x()
