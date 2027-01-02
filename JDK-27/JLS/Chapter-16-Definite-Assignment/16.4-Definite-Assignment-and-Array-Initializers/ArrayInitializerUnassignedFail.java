/*
 * @test
 * @summary JLS 16.4: the first variable initializer of an array initializer is
 *          definitely assigned before iff it is definitely assigned before the
 *          array initializer; reading an unassigned local there is an error.
 * @compile/fail/ref=ArrayInitializerUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayInitializerUnassignedFail.java
 */

class ArrayInitializerUnassignedFail {
    void m() {
        int x;
        int[] a = { x };   // error: variable x might not have been initialized
    }
}
