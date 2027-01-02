/*
 * @test
 * @summary JLS 7.7.1: the types declared in the ordinary compilation units
 *          visible to the current module (and only those) may be accessible
 *          to code in the current module; a public type in a package that the
 *          provider module does not export is not accessible to a client
 *          module.
 * @compile/fail/ref=Test.out/modules -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m/module-info.java m/p/Exported.java m/q/Opened.java client/module-info.java client/app/Main.java
 */
