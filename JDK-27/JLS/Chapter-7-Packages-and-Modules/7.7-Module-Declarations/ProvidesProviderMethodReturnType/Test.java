/*
 * @test
 * @summary JLS 7.7.4: if a service provider has a provider method, its return
 *          type must be a subtype of the service specified in the provides
 *          directive; Object is not a subtype of S.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java m/p/S.java m/p/P.java
 */
