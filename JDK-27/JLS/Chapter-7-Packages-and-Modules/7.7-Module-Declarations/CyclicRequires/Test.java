/*
 * @test
 * @summary JLS 7.7.1: it is a compile-time error if resolution, with the
 *          current module as the only root module, fails because the module
 *          directly or indirectly expresses a dependence on itself (ma
 *          requires mb and mb requires ma).
 * @compile/fail/ref=Test.out/modules -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ma/module-info.java mb/module-info.java
 */
