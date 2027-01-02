/*
 * @test
 * @summary JLS 8.10: it is a compile-time error if a record declaration has the
 *          modifier abstract.
 * @compile/fail/ref=RecordModifierAbstract.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordModifierAbstract.java
 */
abstract record RecordModifierAbstract(int x) {}   // error: modifier abstract not allowed here
