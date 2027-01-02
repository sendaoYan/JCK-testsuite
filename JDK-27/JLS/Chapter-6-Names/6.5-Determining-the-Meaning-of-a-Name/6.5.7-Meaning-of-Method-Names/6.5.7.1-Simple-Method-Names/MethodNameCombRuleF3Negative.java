/*
 * @test
 * @summary JLS 6.5.7.1 Example 6.5.7.1-1: in an anonymous subclass of Super,
 *          f3(0) is a compile-time error because Super declares f3(String) and
 *          f3(int,int), neither is applicable, and class Test is not searched.
 * @compile/fail/ref=MethodNameCombRuleF3Negative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodNameCombRuleF3Negative.java
 */

class Super {
    void f3(String s) {}
    void f3(int i1, int i2) {}
}

class MethodNameCombRuleF3Negative {
    void f3(int i) {}

    void m() {
        new Super() {
            {
                f3(0);   // error: Super.f3(String) and Super.f3(int,int) not applicable
            }
        };
    }
}
