/*
 * @test
 * @summary JLS 8.10.1: it is a compile-time error for a record declaration to have
 *          two record components with the same name.
 * @compile/fail/ref=DuplicateRecordComponentName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DuplicateRecordComponentName.java
 */

record DuplicateRecordComponentName(int x, int x) {}   // error: duplicate component
