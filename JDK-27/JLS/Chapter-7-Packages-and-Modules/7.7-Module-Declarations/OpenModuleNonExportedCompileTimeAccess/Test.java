/*
 * @test
 * @summary JLS 7.7: an open module grants access at compile time to types in
 *          only those packages which are explicitly exported; referencing a
 *          type in a non-exported package of an open module is a compile-time
 *          error.
 * @compile/fail/ref=Test.out/modules -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US openmod/module-info.java openmod/p/Exported.java openmod/q/Hidden.java client/module-info.java client/app/Main.java
 */
