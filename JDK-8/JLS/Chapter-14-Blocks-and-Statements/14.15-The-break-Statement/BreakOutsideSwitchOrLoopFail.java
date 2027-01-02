/*
 * @test
 * @summary JLS 14.15 (Java SE 8): if no switch, while, do, or for statement in
 *          the immediately enclosing method, constructor, or initializer
 *          contains an unlabeled break statement, a compile-time error occurs.
 * @compile/fail/ref=BreakOutsideSwitchOrLoopFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BreakOutsideSwitchOrLoopFail.java
 */

class BreakOutsideSwitchOrLoopFail {
    void m() {
        break;   // error: break outside switch or loop
    }
}
