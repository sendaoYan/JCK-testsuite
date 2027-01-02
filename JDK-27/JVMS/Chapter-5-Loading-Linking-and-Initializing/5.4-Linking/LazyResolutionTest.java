/*
 * @test
 * @summary JVMS 5.4: a symbolic reference to a dynamically-computed constant
 *          is not resolved until the ldc instruction that references it
 *          executes, and a call site is not resolved (bootstrap method not
 *          invoked) until its invokedynamic instruction executes; once
 *          resolved, repeated execution does not re-run the bootstrap method.
 * @compile LazyResolution.jasm
 * @run main LazyResolutionTest
 */

import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantCallSite;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class LazyResolutionTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static int condyCount;
    static int indyCount;

    public static Object condyBsm(MethodHandles.Lookup lookup, String name, Class<?> type) {
        condyCount++;
        return "condy-value";
    }

    public static CallSite indyBsm(MethodHandles.Lookup lookup, String name, MethodType type)
            throws Throwable {
        indyCount++;
        return new ConstantCallSite(lookup.findStatic(
                LazyResolutionTest.class, "indyTarget", type));
    }

    public static String indyTarget() { return "indy-value"; }

    public static void main(String[] args) throws Exception {
        // Condy: class load and initialization do not resolve the constant.
        Class<?> condy = Class.forName("LazyCondy");
        check(condyCount == 0, "loading LazyCondy does not resolve the dynamic constant");
        check(condy.getMethod("noLdc").invoke(null).equals(1), "noLdc returns 1");
        check(condyCount == 0, "executing a method without ldc does not resolve the constant");
        check("condy-value".equals(condy.getMethod("get").invoke(null)),
                "ldc resolves the dynamic constant");
        check(condyCount == 1, "condy bootstrap invoked once, got " + condyCount);
        check("condy-value".equals(condy.getMethod("get").invoke(null)),
                "second ldc returns the resolved value");
        check(condyCount == 1, "resolved dynamic constant is cached, got " + condyCount);

        // invokedynamic: class load and other methods do not resolve the call site.
        Class<?> indy = Class.forName("LazyIndy");
        check(indyCount == 0, "loading LazyIndy does not resolve the call site");
        check(indy.getMethod("noCall").invoke(null).equals(2), "noCall returns 2");
        check(indyCount == 0, "executing a method without invokedynamic does not resolve the site");
        check("indy-value".equals(indy.getMethod("call").invoke(null)),
                "invokedynamic resolves the call site");
        check(indyCount == 1, "call site bootstrap invoked once, got " + indyCount);
        check("indy-value".equals(indy.getMethod("call").invoke(null)),
                "second invokedynamic returns the resolved site");
        check(indyCount == 1, "resolved call site is cached, got " + indyCount);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
