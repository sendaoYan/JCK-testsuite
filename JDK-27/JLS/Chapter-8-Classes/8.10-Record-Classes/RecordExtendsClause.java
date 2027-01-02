/*
 * @test
 * @summary JLS 8.10: a record declaration does not have an extends clause, so it
 *          is not possible to explicitly declare a direct superclass type.
 * @compile/fail/ref=RecordExtendsClause.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordExtendsClause.java
 */
class RecordExtendsBase {}

record RecordExtendsClause(int x) extends RecordExtendsBase {}   // error: syntax error, record has no extends
