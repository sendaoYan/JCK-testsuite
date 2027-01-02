/*
 * @test
 * @summary JLS 8.1.1.2: it is a compile-time error if a class has a sealed direct
 *          superinterface and is not declared final, sealed, or non-sealed.
 * @compile/fail/ref=SealedInterfaceSubclassMustDeclareExtensibility.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SealedInterfaceSubclassMustDeclareExtensibility.java
 */
sealed interface SealedI permits SealedInterfaceSubclassMustDeclareExtensibility {}

class SealedInterfaceSubclassMustDeclareExtensibility implements SealedI {
    // error: must be final/sealed/non-sealed
}
