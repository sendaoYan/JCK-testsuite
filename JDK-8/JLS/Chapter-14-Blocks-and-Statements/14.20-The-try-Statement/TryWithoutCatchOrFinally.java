/*
 * @test
 * @summary JLS 14.20: a try statement must have at least one catch clause, a
 *          finally block, or a resource declaration; a bare try block is a
 *          compile-time error.
 * @compile/fail/ref=TryWithoutCatchOrFinally.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryWithoutCatchOrFinally.java
 */

class TryWithoutCatchOrFinally {
    void m() {
        try { }   // error: 'try' without catch, finally or resource declarations
    }
}
