/*
 * @test
 * @summary JLS 7.7.4: every service provider must be a public class or
 *          interface that is either top level or static; a non-static inner
 *          class as provider is a compile-time error.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java m/p/S.java m/p/Outer.java
 */
