/*
 * @test
 * @summary JLS 7.6 (Java SE 8): a top level type declaration may not contain the
 *          static modifier.
 * @compile/fail/ref=TopLevelStaticModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TopLevelStaticModifier.java
 */

static class TopLevelStaticModifier {}
