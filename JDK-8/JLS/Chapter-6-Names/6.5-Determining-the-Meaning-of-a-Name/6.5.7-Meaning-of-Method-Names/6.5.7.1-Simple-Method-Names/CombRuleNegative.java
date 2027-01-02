/*
 * @test
 * @summary JLS 6.5.7.1 Example 6.5.7.1-1 (Java SE 8): the comb rule. In the
 *          anonymous subclass of Super, inherited members f2 and f3 hide the
 *          enclosing class's f2 and f3, so f2(0) and f3(0) are compile-time
 *          errors even though the enclosing class has applicable methods.
 * @compile/fail/ref=CombRuleNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CombRuleNegative.java
 */

class Super {
    void f2(String s) {}
    void f3(String s) {}
    void f3(int i1, int i2) {}
}

class CombRuleNegative {
    void f1(int i) {}
    void f2(int i) {}
    void f3(int i) {}

    void m() {
        new Super() {
            {
                f2(0);   // error: Super.f2(String) is not applicable
                f3(0);   // error: neither Super.f3 overload is applicable
            }
        };
    }
}
