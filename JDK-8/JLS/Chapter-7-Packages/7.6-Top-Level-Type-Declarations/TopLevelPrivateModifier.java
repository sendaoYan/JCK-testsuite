/*
 * @test
 * @summary JLS 7.6 (Java SE 8): a top level type declaration may not contain the
 *          private access modifier.
 * @compile/fail/ref=TopLevelPrivateModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TopLevelPrivateModifier.java
 */

private class TopLevelPrivateModifier {}
