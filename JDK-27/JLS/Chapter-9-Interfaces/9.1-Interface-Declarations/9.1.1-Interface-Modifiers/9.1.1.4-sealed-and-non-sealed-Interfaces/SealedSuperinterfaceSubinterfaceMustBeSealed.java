/*
 * @test
 * @summary JLS 9.1.1.4: it is a compile-time error if an interface has a sealed
 *          direct superinterface and is not declared sealed or non-sealed.
 * @compile/fail/ref=SealedSuperinterfaceSubinterfaceMustBeSealed.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SealedSuperinterfaceSubinterfaceMustBeSealed.java
 */

sealed interface S permits X {}

interface X extends S {}   // error: must be sealed or non-sealed
