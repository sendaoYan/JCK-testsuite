/*
 * @test
 * @summary JLS 9.1.1 (Java SE 8): the static modifier pertains only to member
 *          interfaces, not to top level interfaces.
 * @compile/fail/ref=TopLevelInterfaceCannotBeStatic.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TopLevelInterfaceCannotBeStatic.java
 */

static interface TopLevelInterfaceCannotBeStatic {}   // error: modifier static not allowed here
