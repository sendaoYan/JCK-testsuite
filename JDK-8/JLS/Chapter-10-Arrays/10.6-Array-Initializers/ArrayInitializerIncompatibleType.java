/*
 * @test
 * @summary JLS 10.6 (Java SE 8): each variable initializer must be
 *          assignment-compatible with the array's component type.
 * @compile/fail/ref=ArrayInitializerIncompatibleType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayInitializerIncompatibleType.java
 */

class ArrayInitializerIncompatibleType {
    void m() {
        int[] a = { 1, "two" };   // error: incompatible types
    }
}
