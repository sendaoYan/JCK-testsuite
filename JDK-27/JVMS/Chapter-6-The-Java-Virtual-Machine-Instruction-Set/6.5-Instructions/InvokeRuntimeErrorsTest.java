/*
 * @test
 * @summary JVMS 6.5: invoke* runtime and linking exceptions.  A null receiver
 *          gives NullPointerException for invokevirtual, invokeinterface and
 *          invokespecial; invokestatic on an instance method and invokevirtual
 *          / invokeinterface on a static method give
 *          IncompatibleClassChangeError; invokeinterface selecting a
 *          non-public non-private method gives IllegalAccessError, selecting
 *          an abstract method gives AbstractMethodError; an unbound native
 *          method gives UnsatisfiedLinkError; invokespecial <init> naming a
 *          subclass that does not declare <init> gives NoSuchMethodError;
 *          invokeinterface of Object.toString resolves and returns non-null;
 *          MethodHandle.invokeExact with a mismatched type gives
 *          WrongMethodTypeException.
 * @compile InvokeRuntimeHelper.java
 * @compile InvokeRuntimeErrors.jasm
 * @run main InvokeRuntimeErrorsTest
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class InvokeRuntimeErrorsTest {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int zero() { return 0; }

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
        Throwable t;

        t = caught(() -> InvokeRuntimeErrors.virtNull());
        check(t instanceof NullPointerException, "invokevirtual null receiver -> NPE, got " + t);

        t = caught(() -> InvokeRuntimeErrors.ifaceNull());
        check(t instanceof NullPointerException, "invokeinterface null receiver -> NPE, got " + t);

        t = caught(() -> InvokeRuntimeErrors.specNull());
        check(t instanceof NullPointerException, "invokespecial null receiver -> NPE, got " + t);

        t = caught(() -> InvokeRuntimeErrors.staticOnInstance());
        check(t instanceof IncompatibleClassChangeError, "invokestatic on instance method -> ICCE, got " + t);

        t = caught(() -> InvokeRuntimeErrors.virtOnStatic());
        check(t instanceof IncompatibleClassChangeError, "invokevirtual on static method -> ICCE, got " + t);

        t = caught(() -> InvokeRuntimeErrors.ifaceOnStatic());
        check(t instanceof IncompatibleClassChangeError, "invokeinterface on static method -> ICCE, got " + t);

        t = caught(() -> InvokeRuntimeErrors.ifaceNonPublic());
        check(t instanceof IllegalAccessError, "invokeinterface non-public selected method -> IllegalAccessError, got " + t);

        check(InvokeRuntimeErrors.ifaceToString(new RTITarget()) != null,
              "invokeinterface RTIface.toString resolves Object.toString and returns non-null");

        t = caught(() -> InvokeRuntimeErrors.badInit());
        check(t instanceof NoSuchMethodError, "invokespecial <init> naming subclass -> NoSuchMethodError, got " + t);

        MethodHandle mh = MethodHandles.lookup().findStatic(
                InvokeRuntimeErrorsTest.class, "zero", MethodType.methodType(int.class));
        t = caught(() -> InvokeRuntimeErrors.invokeExactBad(mh));
        check(t instanceof java.lang.invoke.WrongMethodTypeException,
              "MethodHandle.invokeExact type mismatch -> WrongMethodTypeException, got " + t);

        t = caught(() -> InvokeRuntimeErrors.callMissingNative());
        check(t instanceof UnsatisfiedLinkError, "unbound native method -> UnsatisfiedLinkError, got " + t);

        t = caught(() -> InvokeRuntimeErrors.ifaceAbstract());
        check(t instanceof AbstractMethodError, "invokeinterface abstract method -> AbstractMethodError, got " + t);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
