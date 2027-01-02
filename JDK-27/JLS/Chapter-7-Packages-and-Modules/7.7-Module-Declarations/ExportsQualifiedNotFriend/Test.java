/*
 * @test
 * @summary JLS 7.7.2: for a qualified exports directive, the public types in
 *          the package are accessible solely to code in the modules specified
 *          in the to clause (friends); a third module that requires the
 *          provider cannot access the package.
 * @compile/fail/ref=Test.out/modules -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US provider/module-info.java provider/pub/Api.java friend/module-info.java other/module-info.java other/app/Main.java
 */
