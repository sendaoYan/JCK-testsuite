/*
 * @test
 * @summary JLS 16.4 (Java SE 8): before a variable initializer other than the
 *          first in an array initializer, V is [un]assigned iff it is
 *          [un]assigned after the initializer to its left; x is not assigned
 *          before it is read as the second element.
 * @compile/fail/ref=ArrayInitializerUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayInitializerUnassignedFail.java
 */

class ArrayInitializerUnassignedFail {
    void m() {
        int x;
        int[] a = { 1, x };   // error: variable x might not have been initialized
    }
}
