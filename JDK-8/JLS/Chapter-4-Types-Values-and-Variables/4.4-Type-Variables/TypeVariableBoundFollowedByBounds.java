/*
 * @test
 * @summary JLS 4.4 (Java SE 8): a type variable bound may be a single type
 *          variable, but a type variable may not be followed by additional
 *          bounds; U extends T & Runnable is a compile-time error.
 * @compile/fail/ref=TypeVariableBoundFollowedByBounds.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeVariableBoundFollowedByBounds.java
 */

class TypeVariableBoundFollowedByBounds {
    <T, U extends T & Runnable> void m(U u) {}
}
