/*
 * @test
 * @summary JLS 8.6: an instance initializer that always completes abruptly
 *          cannot complete normally, which is a compile-time error.
 * @compile/fail/ref=InstanceInitializerThrowCannotCompleteNormally.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceInitializerThrowCannotCompleteNormally.java
 */
class InstanceInitializerThrowCannotCompleteNormally {
    {
        throw new RuntimeException();   // error: initializer must be able to complete normally
    }
}
