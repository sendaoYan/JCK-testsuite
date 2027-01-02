/*
 * @test
 * @summary JLS 8.10: it is a compile-time error if a record declaration has the
 *          modifier sealed.
 * @compile/fail/ref=RecordModifierSealed.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordModifierSealed.java
 */
sealed record RecordModifierSealed(int x) {}   // error: sealed not allowed on a record (javac rejects it syntactically)
