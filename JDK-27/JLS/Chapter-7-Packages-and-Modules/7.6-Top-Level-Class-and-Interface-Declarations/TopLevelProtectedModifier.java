/*
 * @test
 * @summary JLS 7.6: a top level class or interface declaration must not contain
 *          the access modifier protected.
 * @compile/fail/ref=TopLevelProtectedModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TopLevelProtectedModifier.java
 */

protected class TopLevelProtectedModifier {   // error: modifier protected not allowed
}
