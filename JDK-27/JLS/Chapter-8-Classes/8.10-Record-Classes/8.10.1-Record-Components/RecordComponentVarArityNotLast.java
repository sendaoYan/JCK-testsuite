/*
 * @test
 * @summary JLS 8.10.1: it is a compile-time error if a variable arity record
 *          component appears anywhere in the list of record components except
 *          the last position.
 * @compile/fail/ref=RecordComponentVarArityNotLast.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordComponentVarArityNotLast.java
 */
record RecordComponentVarArityNotLast(int... xs, int y) {}   // error: variable arity must be last
