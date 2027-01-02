/*
 * @test
 * @summary JLS 9.1.4: every permitted direct subclass specified by a permits
 *          clause must be a direct subclass or direct subinterface of the
 *          sealed interface, or a compile-time error occurs.
 * @compile/fail/ref=SealedInterfacePermitsNonSubtype.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SealedInterfacePermitsNonSubtype.java
 */

sealed interface SealedInterfacePermitsNonSubtype permits C {}

class C {}   // error: C does not implement the sealed interface
