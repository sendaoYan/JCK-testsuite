/*
 * @test
 * @summary JLS 8.6 (Java SE 8): it is a compile-time error if an instance
 *          initializer cannot complete normally.
 * @compile/fail/ref=InstanceInitializerCannotCompleteNormally.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceInitializerCannotCompleteNormally.java
 */

class InstanceInitializerCannotCompleteNormally {
    {
        while (true);   // error: initializer must be able to complete normally
    }
}
