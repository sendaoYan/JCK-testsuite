/*
 * @test
 * @summary JLS 14.3 (Example 14.3-1): a use of a local class name before its
 *          declaration refers to an enclosing member class; a local class name
 *          may be redeclared in a more deeply nested class and after the scope
 *          of a prior declaration ends.
 * @run main LocalClassScopeExample1431
 */

public class LocalClassScopeExample1431 {
    static class Cyclic { }

    void foo() {
        Object before = new Cyclic();   // refers to the member class
        class Cyclic extends LocalClassScopeExample1431.Cyclic { }
        Object local = new Cyclic();
        if (before.getClass() == local.getClass())
            throw new AssertionError("before and local should have different classes");
        {
            class Local { }
            class AnotherLocal {
                void bar() {
                    class Local { }   // ok: more deeply nested class
                }
            }
            new AnotherLocal().bar();
        }
        class Local { }   // ok: outside the scope of the prior Local
        if (!(new Local() instanceof Local)) throw new AssertionError("Local");
    }

    public static void main(String[] args) {
        new LocalClassScopeExample1431().foo();
        System.out.println("PASS");
    }
}
