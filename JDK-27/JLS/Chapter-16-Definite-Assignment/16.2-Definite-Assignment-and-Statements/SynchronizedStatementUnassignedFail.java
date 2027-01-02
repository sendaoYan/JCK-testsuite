/*
 * @test
 * @summary JLS 16.2.14: a variable is definitely assigned after
 *          synchronized (e) S iff it is definitely assigned after S; when S
 *          assigns it only conditionally it is not definitely assigned after
 *          the synchronized statement.
 * @compile/fail/ref=SynchronizedStatementUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SynchronizedStatementUnassignedFail.java
 */

class SynchronizedStatementUnassignedFail {
    int m(Object o, boolean b) {
        int x;
        synchronized (o) {
            if (b) x = 1;
        }
        return x;   // error: variable x might not have been initialized
    }
}
