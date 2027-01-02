/*
 * @test
 * @summary JLS 8.3.1.4 (Java SE 8): it is a compile-time error if a final variable
 *          is also declared volatile.
 * @compile/fail/ref=VolatileFinalConflict.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VolatileFinalConflict.java
 */
class VolatileFinalConflict {
    final volatile int x;   // error: illegal combination of modifiers
}
