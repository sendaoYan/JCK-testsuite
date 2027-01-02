/*
 * @test
 * @summary JLS 7.7.4: if a service provider does not have a provider method,
 *          it must have a provider constructor (a public constructor with no
 *          formal parameters); a provider whose only constructor takes an
 *          argument is a compile-time error.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java m/p/S.java m/p/P.java
 */
