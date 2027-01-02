/*
 * @test
 * @summary JLS 14.20: a catch clause may appear only as part of a try
 *          statement; an orphaned catch is a compile-time error.
 * @compile/fail/ref=CatchWithoutTry.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchWithoutTry.java
 */

class CatchWithoutTry {
    void m() {
        catch (Exception e) { }   // error: 'catch' without 'try'
    }
}
