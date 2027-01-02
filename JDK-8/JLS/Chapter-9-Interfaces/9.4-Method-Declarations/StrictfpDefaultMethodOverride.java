/*
 * @test
 * @summary JLS 9.4.1.1 (Java SE 8): the presence or absence of the strictfp
 *          modifier has no effect on the rules for overriding methods; a
 *          strictfp default method may override a non-strictfp one and a
 *          non-strictfp default method may override a strictfp one.
 * @run main StrictfpDefaultMethodOverride
 */

import java.lang.reflect.Modifier;

public class StrictfpDefaultMethodOverride {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface A {
        default double f() { return 1.0; }
    }
    interface B extends A {
        strictfp default double f() { return A.super.f() + 1.0; }
    }
    strictfp interface SA {
        default double g() { return 3.0; }
    }
    interface SB extends SA {
        default double g() { return SA.super.g() + 1.0; }
    }
    static class C implements B {}
    static class D implements SB {}

    public static void main(String[] args) throws Exception {
        check(new C().f() == 2.0, "strictfp default overrides non-strictfp default and dispatches");
        check(new D().g() == 4.0, "non-strictfp default overrides strictfp default and dispatches");
        check(Modifier.isStrict(B.class.getMethod("f").getModifiers()),
              "overriding method carries ACC_STRICT");
        check(!Modifier.isStrict(SB.class.getMethod("g").getModifiers()),
              "non-strictfp overriding method does not carry ACC_STRICT");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
