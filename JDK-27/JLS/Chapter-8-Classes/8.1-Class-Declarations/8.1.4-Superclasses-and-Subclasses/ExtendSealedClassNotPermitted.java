/*
 * @test
 * @summary JLS 8.1.4: it is a compile-time error if the ClassType names a class
 *          that is sealed and the class being declared is not a permitted direct
 *          subclass of the named class.
 * @compile/fail/ref=ExtendSealedClassNotPermitted.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExtendSealedClassNotPermitted.java
 */
sealed class SealedBase permits SealedGood {}

final class SealedGood extends SealedBase {}

class ExtendSealedClassNotPermitted extends SealedBase {
    // error: class is not allowed to extend sealed class SealedBase
}
