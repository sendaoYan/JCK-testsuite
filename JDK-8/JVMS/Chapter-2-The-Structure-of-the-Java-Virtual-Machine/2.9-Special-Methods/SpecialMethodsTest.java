/*
 * @test
 * @summary JVMS 2.9 (Java SE 8): special methods -- an instance initialization
 *          method is invoked only by invokespecial and only on uninitialized
 *          instances; a static void no-arg <clinit> is the class
 *          initialization method invoked implicitly by the JVM (a non-static
 *          <clinit> in a v51+ class is not an initialization method and is
 *          never invoked; a Methodref naming <clinit> is malformed per
 *          4.4.2); and MethodHandle.invoke/invokeExact are signature polymorphic.
 * @compile SpecialMethodsHolder.java SpecialMethodsInitVirtual.jasm SpecialMethodsInitOnInitialized.jasm SpecialMethodsClinit.jasm SpecialMethodsClinitCall.jasm SpecialMethodsClinitNonStatic.jasm SpecialMethodsPolymorphic.jasm
 * @run main SpecialMethodsTest
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class SpecialMethodsTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int add(int a, int b) { return a + b; }

    static void expectVerifyError(String name) {
        try {
            Class.forName(name);
            throw new AssertionError(name + ": no VerifyError thrown");
        } catch (VerifyError expected) {
            passed++;
        } catch (ClassNotFoundException e) {
            throw new AssertionError(name + ": class not found", e);
        }
    }

    public static void main(String[] args) throws Throwable {
        // <init> may be invoked only by invokespecial (JVMS 2.9, 4.9.1).
        expectVerifyError("SpecialMethodsInitVirtual");

        // <init> may be invoked only on an uninitialized instance (JVMS 2.9).
        expectVerifyError("SpecialMethodsInitOnInitialized");

        // A static <clinit>()V is invoked implicitly during class initialization.
        Class.forName("SpecialMethodsClinit");
        check(SpecialMethodsHolder.clinitValue == 42, "static <clinit> ran during class initialization");
        check(((Integer) Class.forName("SpecialMethodsClinit")
                .getMethod("getClinitValue").invoke(null)).intValue() == 42,
                "getClinitValue sees the value written by <clinit>");

        // <clinit> is never invoked directly by an instruction (JVMS 2.9, 4.9.1).
        // A CONSTANT_Methodref naming <clinit> is already malformed (JVMS 4.4.2:
        // a method name beginning with '<' in a Methodref must be <init>), so the
        // class is rejected at format checking with ClassFormatError.
        try {
            Class.forName("SpecialMethodsClinitCall");
            throw new AssertionError("SpecialMethodsClinitCall: not rejected");
        } catch (ClassFormatError expected) {
            passed++;
        }

        // In a v51+ class a non-static method named <clinit> is not the class
        // initialization method: the JVM never invokes it (JVMS 2.9).
        Class.forName("SpecialMethodsClinitNonStatic");
        check(SpecialMethodsHolder.nonStaticClinitValue == 0,
                "non-static <clinit> in a v52 class is not invoked by the JVM");

        // Signature polymorphic methods: declared native varargs Object-returning
        // single Object[] parameter methods of java.lang.invoke.MethodHandle.
        Method invokeExact = MethodHandle.class.getDeclaredMethod("invokeExact", Object[].class);
        Method invoke = MethodHandle.class.getDeclaredMethod("invoke", Object[].class);
        check(Modifier.isNative(invokeExact.getModifiers()) && invokeExact.isVarArgs()
                && invokeExact.getReturnType() == Object.class,
                "invokeExact is native varargs returning Object");
        check(Modifier.isNative(invoke.getModifiers()) && invoke.isVarArgs()
                && invoke.getReturnType() == Object.class,
                "invoke is native varargs returning Object");

        // invokeExact is typed by the descriptor in the invokevirtual instruction.
        MethodHandle adder = MethodHandles.lookup().findStatic(SpecialMethodsTest.class, "add",
                MethodType.methodType(int.class, int.class, int.class));
        int sum = (Integer) Class.forName("SpecialMethodsPolymorphic")
                .getMethod("invokeExactInt", MethodHandle.class, int.class, int.class)
                .invoke(null, adder, 20, 22);
        check(sum == 42, "invokeExact with descriptor (II)I invokes the int-adder handle");

        // invoke performs asType conversion to the instruction descriptor.
        MethodHandle identity = MethodHandles.identity(int.class);
        long widened = (Long) Class.forName("SpecialMethodsPolymorphic")
                .getMethod("invokeWiden", MethodHandle.class, int.class)
                .invoke(null, identity, 7);
        check(widened == 7L, "invoke with descriptor (I)J widens the int result to long");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
