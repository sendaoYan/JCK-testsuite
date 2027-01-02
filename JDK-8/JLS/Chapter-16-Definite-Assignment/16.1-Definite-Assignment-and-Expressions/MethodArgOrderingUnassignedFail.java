/*
 * @test
 * @summary JLS 16.1.10 (Java SE 8): an argument expression other than the
 *          first is [un]assigned before it iff it is [un]assigned after the
 *          argument expression to its left; the first argument x is not
 *          definitely assigned before the second argument assigns it.
 * @compile/fail/ref=MethodArgOrderingUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodArgOrderingUnassignedFail.java
 */

class MethodArgOrderingUnassignedFail {
    static int f(int a, int b) { return a + b; }
    void m() {
        int x;
        int y = f(x, (x = 1));   // error: variable x might not have been initialized
    }
}
