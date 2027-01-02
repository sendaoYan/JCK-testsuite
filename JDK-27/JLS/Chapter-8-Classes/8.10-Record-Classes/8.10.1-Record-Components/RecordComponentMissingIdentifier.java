/*
 * @test
 * @summary JLS 8.10.1: every declaration of a record component must include an
 *          Identifier, otherwise a compile-time error occurs.
 * @compile/fail/ref=RecordComponentMissingIdentifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordComponentMissingIdentifier.java
 */
record RecordComponentMissingIdentifier(int) {}   // error: identifier expected
