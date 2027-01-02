/*
 * @test
 * @summary JLS 16.6: a variable V is definitely assigned before an anonymous
 *          class declaration within the scope of V iff V is definitely assigned
 *          after the class instance creation expression that declares the
 *          anonymous class; a local that is never assigned is not definitely
 *          assigned inside the anonymous class body, which is a compile-time
 *          error.
 * @compile/fail/ref=AnonymousClassUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousClassUnassignedFail.java
 */

class AnonymousClassUnassignedFail {
    void m() {
        int x;
        Runnable r = new Runnable() {
            public void run() { int y = x; }   // error: variable x might not have been initialized
        };
    }
}
