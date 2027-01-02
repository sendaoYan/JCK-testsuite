/*
 * @test
 * @summary JLS 7.4.3: a package is uniquely visible to a module only if it is
 *          exported by exactly one module that the module reads; JLS 7.5.2:
 *          it is a compile-time error if the package named by a
 *          type-import-on-demand declaration is not uniquely visible to the
 *          current module (m3 reads m1 and m2, both of which export p).
 * @compile/fail/ref=Test.out/modules -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US m1/module-info.java m1/p/A.java m2/module-info.java m2/p/B.java m3/module-info.java m3/q/C.java
 */
