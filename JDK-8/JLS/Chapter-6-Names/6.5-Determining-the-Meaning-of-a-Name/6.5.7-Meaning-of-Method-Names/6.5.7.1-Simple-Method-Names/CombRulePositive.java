/*
 * @test
 * @summary JLS 6.5.7.1 Example 6.5.7.1-1 (Java SE 8): the comb rule. The
 *          anonymous subclass of Super has no member named f1, so the search
 *          continues to the enclosing class and f1(0) resolves to its f1(int).
 * @run main CombRulePositive
 */

class Super {
    void f2(String s) {}
    void f3(String s) {}
    void f3(int i1, int i2) {}
}

public class CombRulePositive {
    static int f1Calls = 0;

    void f1(int i) { f1Calls++; }
    void f2(int i) {}
    void f3(int i) {}

    void m() {
        new Super() {
            {
                f1(0);   // OK, resolves to enclosing CombRulePositive.f1(int)
            }
        };
    }

    public static void main(String[] args) {
        CombRulePositive t = new CombRulePositive();
        t.m();
        if (f1Calls != 1)
            throw new AssertionError("f1(0) did not resolve to enclosing f1, calls=" + f1Calls);
        System.out.println("PASS");
    }
}
