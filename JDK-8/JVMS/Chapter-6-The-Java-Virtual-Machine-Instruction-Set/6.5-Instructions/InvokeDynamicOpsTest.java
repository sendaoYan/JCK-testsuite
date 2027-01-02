/*
 * @test
 * @summary JVMS 6.5 / 5.4.3.6: invokedynamic links through its bootstrap
 *          method.  The bootstrap receives Lookup, name, MethodType and
 *          unboxed static arguments (int, long, String, float, double); a
 *          bootstrap exception E yields BootstrapMethodError whose cause is E;
 *          returning a non-CallSite or null yields BootstrapMethodError; a
 *          target whose type differs from the call site descriptor yields
 *          BootstrapMethodError; a bootstrap method handle whose type cannot
 *          accept the pushed arguments yields BootstrapMethodError wrapping
 *          WrongMethodTypeException; two identical lexical call sites are resolved
 *          independently (bootstrap called twice, distinct CallSite objects).
 * @compile InvokeDynamicBootstrap.java
 * @compile InvokeDynamicOps.jasm
 * @run main InvokeDynamicOpsTest
 */

public class InvokeDynamicOpsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Throwing { void run() throws Throwable; }

    static Throwable caught(Throwing r) {
        try {
            r.run();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    public static void main(String[] args) throws Throwable {
        check(InvokeDynamicOps.callWithArgs() == 42, "normal bootstrap target returns 42");
        check(InvokeDynamicBootstrap.argsCalls == 1, "bootstrap ran once");
        check(InvokeDynamicBootstrap.seenLookupClass == InvokeDynamicOps.class,
              "bootstrap Lookup is for the declaring class");
        check("callArgs".equals(InvokeDynamicBootstrap.seenName), "bootstrap receives call site name");
        check(InvokeDynamicBootstrap.seenType.equals(
                java.lang.invoke.MethodType.methodType(int.class)),
              "bootstrap receives call site MethodType ()int");
        check(InvokeDynamicBootstrap.seenInt == 7, "static int argument passed unboxed");
        check(InvokeDynamicBootstrap.seenLong == 9L, "static long argument passed unboxed");
        check("hi".equals(InvokeDynamicBootstrap.seenString), "static String argument passed");
        check(InvokeDynamicBootstrap.seenFloat == 1.5f, "static float argument passed unboxed");
        check(InvokeDynamicBootstrap.seenDouble == 2.5d, "static double argument passed unboxed");

        Throwable t = caught(() -> InvokeDynamicOps.callThrows());
        check(t instanceof BootstrapMethodError, "bootstrap throwing E -> BootstrapMethodError, got " + t);
        check(t.getCause() == InvokeDynamicBootstrap.failure,
              "BootstrapMethodError wraps the exact exception E, cause=" + t.getCause());

        t = caught(() -> InvokeDynamicOps.callNonCallSite());
        check(t instanceof BootstrapMethodError, "non-CallSite result -> BootstrapMethodError, got " + t);

        t = caught(() -> InvokeDynamicOps.callNull());
        check(t instanceof BootstrapMethodError, "null result -> BootstrapMethodError, got " + t);

        t = caught(() -> InvokeDynamicOps.callBadTarget());
        check(t instanceof BootstrapMethodError, "wrong target type -> BootstrapMethodError, got " + t);

        t = caught(() -> InvokeDynamicOps.callWrongArity());
        check(t instanceof BootstrapMethodError,
              "bootstrap argument arity mismatch -> BootstrapMethodError, got " + t);
        check(t.getCause() instanceof java.lang.invoke.WrongMethodTypeException,
              "wrong bootstrap arity wraps WrongMethodTypeException, cause=" + t.getCause());

        check(InvokeDynamicOps.callSiteA() == 5, "first call site returns 5");
        check(InvokeDynamicBootstrap.countCalls == 1, "bootstrap ran once for first call site");
        check(InvokeDynamicOps.callSiteA() == 5, "second execution of first call site");
        check(InvokeDynamicBootstrap.countCalls == 1, "bootstrap not re-run for same call site");
        check(InvokeDynamicOps.callSiteB() == 5, "second call site returns 5");
        check(InvokeDynamicBootstrap.countCalls == 2, "bootstrap ran once for second call site");
        check(InvokeDynamicBootstrap.sites[0] != null && InvokeDynamicBootstrap.sites[1] != null
              && InvokeDynamicBootstrap.sites[0] != InvokeDynamicBootstrap.sites[1],
              "two call sites have distinct CallSite objects");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
