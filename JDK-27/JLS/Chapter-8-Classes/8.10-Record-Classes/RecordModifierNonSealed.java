/*
 * @test
 * @summary JLS 8.10: it is a compile-time error if a record declaration has the
 *          modifier non-sealed.
 * @compile/fail/ref=RecordModifierNonSealed.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordModifierNonSealed.java
 */
non-sealed record RecordModifierNonSealed(int x) {}   // error: non-sealed not allowed on a record (javac rejects it syntactically)
