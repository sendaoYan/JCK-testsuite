/*
 * @test
 * @summary JLS 7.7.4: every service provider must be declared in the current
 *          module; a provides directive naming a provider declared in another
 *          module is a compile-time error.
 * @compile/fail/ref=Test.out/modules -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java m/p/Keep.java n/module-info.java n/n/S.java n/n/P.java
 */
