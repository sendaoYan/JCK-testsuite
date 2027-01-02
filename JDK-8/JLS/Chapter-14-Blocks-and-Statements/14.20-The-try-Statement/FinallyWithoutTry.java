/*
 * @test
 * @summary JLS 14.20: a finally block may appear only as part of a try
 *          statement; an orphaned finally is a compile-time error.
 * @compile/fail/ref=FinallyWithoutTry.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FinallyWithoutTry.java
 */

class FinallyWithoutTry {
    void m() {
        finally { }   // error: 'finally' without 'try'
    }
}
