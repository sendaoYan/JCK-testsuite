/*
 * @test
 * @summary JLS 9.1.1: the modifier static pertains only to member interfaces
 *          and local interfaces, so a top level interface may not be static.
 * @compile/fail/ref=TopLevelStaticInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TopLevelStaticInterface.java
 */

static interface TopLevelStaticInterface {}
