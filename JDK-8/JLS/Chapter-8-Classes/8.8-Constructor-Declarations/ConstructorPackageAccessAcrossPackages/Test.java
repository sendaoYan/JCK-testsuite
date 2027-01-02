/*
 * @test
 * @summary JLS 8.8.3 (Java SE 8): a constructor with no access modifiers has
 *          package access, so it cannot be invoked from another package.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US pkg/DefaultAccessCtor.java other/UseDefaultAccessCtor.java
 */
