/*
 * @test
 * @summary JLS 6.4.1: a declaration of a method named n shadows the
 *          declarations of any other methods named n in an enclosing scope.
 *          A method declared in a local class therefore shadows the enclosing
 *          method with the same name, and a simple invocation resolves to the
 *          local class method.
 * @run main LocalClassMethodShadowsEnclosing
 */

public class LocalClassMethodShadowsEnclosing {
    int m() { return 1; }

    int t() {
        class Local {
            int m() { return 2; }
            int call() { return m(); }   // resolves to Local.m(), not enclosing m()
        }
        return new Local().call();
    }

    public static void main(String[] args) {
        if (new LocalClassMethodShadowsEnclosing().t() != 2) {
            throw new AssertionError("local class method must shadow enclosing method");
        }
        System.out.println("PASS");
    }
}
