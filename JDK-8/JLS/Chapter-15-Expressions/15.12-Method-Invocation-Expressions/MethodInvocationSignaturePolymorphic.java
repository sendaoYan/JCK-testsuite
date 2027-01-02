/*
 * @test
 * @summary JLS 15.12.3 (Java SE 8): MethodHandle.invokeExact and invoke are
 *          signature polymorphic - the compile-time parameter types are the
 *          static types of the actual arguments (the null literal having
 *          static type Void), the compile-time result is void for an
 *          expression statement, the erasure of the cast type when the
 *          invocation is the operand of a cast, and Object otherwise.
 * @run main MethodInvocationSignaturePolymorphic
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public class MethodInvocationSignaturePolymorphic {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void sink(String s) { }

    static void sinkVoid(Void v) { }

    public static void main(String[] args) throws Throwable {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle upper = lookup.findVirtual(String.class, "toUpperCase",
                MethodType.methodType(String.class));

        // Operand of a cast: compile-time result is the erasure of the cast type (String).
        String r = (String) upper.invokeExact("abc");
        check("ABC".equals(r), "invokeExact result through a cast");

        // Otherwise the compile-time result is the declared return type Object.
        Object o = upper.invoke("xyz");
        check("XYZ".equals(o), "invoke result has compile-time type Object");

        // Expression statement: compile-time result is void.
        MethodHandle sinkH = lookup.findStatic(MethodInvocationSignaturePolymorphic.class, "sink",
                MethodType.methodType(void.class, String.class));
        sinkH.invokeExact("noop");

        // A null literal has static type Void for signature polymorphic matching.
        MethodHandle sinkVoidH = lookup.findStatic(MethodInvocationSignaturePolymorphic.class, "sinkVoid",
                MethodType.methodType(void.class, Void.class));
        sinkVoidH.invokeExact(null);

        MethodHandle length = lookup.findVirtual(String.class, "length",
                MethodType.methodType(int.class));
        int n = (int) length.invokeExact("hello");
        check(n == 5, "primitive result through a cast");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
