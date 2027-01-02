/*
 * @test
 * @summary JLS 16.6 (Java SE 8): a variable used in the body of an anonymous
 *          class must be definitely assigned before the anonymous class
 *          declaration, which holds iff it is definitely assigned after the
 *          class instance creation expression that declares the class.
 * @compile/fail/ref=AnonymousClassUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousClassUnassignedFail.java
 */

class AnonymousClassUnassignedFail {
    void m() {
        int x;
        Runnable r = new Runnable() {
            public void run() { System.out.println(x); }   // error: variable x might not have been initialized
        };
    }
}
