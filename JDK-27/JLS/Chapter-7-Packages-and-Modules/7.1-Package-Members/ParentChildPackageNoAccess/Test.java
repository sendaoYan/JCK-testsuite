/*
 * @test
 * @summary JLS 7.1: there is no special access relationship between a package
 *          named oliver and another package named oliver.twist; code in
 *          oliver.twist has no better access to package-private types in
 *          oliver than any other package.
 * @compile/fail/ref=Test.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US oliver/Helper.java oliver/twist/T.java
 */
