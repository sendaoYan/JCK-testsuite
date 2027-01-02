/*
 * @test
 * @summary JLS 14.16 (Java SE 8): a continue statement may occur only in a
 *          while, do, or for statement; if no such statement in the immediately
 *          enclosing method, constructor, or initializer contains the continue
 *          statement, a compile-time error occurs.
 * @compile/fail/ref=ContinueOutsideLoopFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ContinueOutsideLoopFail.java
 */

class ContinueOutsideLoopFail {
    void m() {
        continue;   // error: continue outside loop
    }
}
