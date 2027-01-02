/*
 * @test
 * @summary JLS 16.2.14 (Java SE 8): V is definitely assigned after
 *          synchronized (e) S iff it is definitely assigned after S; an
 *          empty synchronized body does not assign x, so x is not definitely
 *          assigned after the synchronized statement.
 * @compile/fail/ref=SynchronizedBodyUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SynchronizedBodyUnassignedFail.java
 */

class SynchronizedBodyUnassignedFail {
    void m() {
        int x;
        synchronized (this) { }
        int y = x;   // error: variable x might not have been initialized
    }
}
