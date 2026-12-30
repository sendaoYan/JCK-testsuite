/*
 * @test
 * @summary JLS 7.6: a top level class or interface declaration must not contain
 *          the modifier static.
 * @compile/fail/ref=TopLevelStaticModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TopLevelStaticModifier.java
 */

static class TopLevelStaticModifier {   // error: modifier static not allowed
}
