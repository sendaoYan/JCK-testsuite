/*
 * @test
 * @summary JLS 9.1.1: the access modifier private pertains only to member
 *          interfaces, so a top level interface may not be declared private.
 * @compile/fail/ref=TopLevelPrivateInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TopLevelPrivateInterface.java
 */

private interface TopLevelPrivateInterface {}
