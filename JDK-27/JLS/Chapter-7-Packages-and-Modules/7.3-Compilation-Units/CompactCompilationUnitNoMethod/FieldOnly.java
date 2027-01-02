/*
 * @test
 * @summary JLS 7.3: a compact compilation unit must contain at least one
 *          method declaration; a compact compilation unit consisting only of
 *          a field declaration is a compile-time error.
 * @compile/fail/ref=FieldOnly.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FieldOnly.java
 */
int x = 1;
