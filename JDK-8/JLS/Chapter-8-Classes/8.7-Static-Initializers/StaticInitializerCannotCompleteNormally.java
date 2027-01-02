/*
 * @test
 * @summary JLS 8.7 (Java SE 8): it is a compile-time error if a static
 *          initializer cannot complete normally.
 * @compile/fail/ref=StaticInitializerCannotCompleteNormally.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticInitializerCannotCompleteNormally.java
 */

class StaticInitializerCannotCompleteNormally {
    static {
        while (true);   // error: initializer must be able to complete normally
    }
}
