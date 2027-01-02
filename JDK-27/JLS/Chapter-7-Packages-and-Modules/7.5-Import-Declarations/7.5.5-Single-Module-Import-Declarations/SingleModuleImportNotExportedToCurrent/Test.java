/*
 * @test
 * @summary JLS 7.5.5: a single-module-import declaration imports only the
 *          public top level classes and interfaces of packages exported by
 *          the named module to the current module (or transitively read
 *          modules). p3 is exported by mone only to mthree, so A3 is not
 *          imported into mzero.
 * @compile/fail/ref=Test.out/modules -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US mzero/module-info.java mzero/q/C.java mone/module-info.java mone/p1/A1.java mone/p2/A2.java mone/p3/A3.java mthree/module-info.java mfour/module-info.java mfour/p10/A10.java mfive/module-info.java mfive/p11/A11.java
 */
