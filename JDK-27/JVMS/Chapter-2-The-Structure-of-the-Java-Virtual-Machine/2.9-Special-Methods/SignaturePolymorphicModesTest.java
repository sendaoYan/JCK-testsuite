/*
 * @test
 * @summary JVMS 2.9.3: a method is signature polymorphic if it is declared in
 *          MethodHandle or VarHandle, has a single formal parameter of type
 *          Object[], and has ACC_VARARGS and ACC_NATIVE set.  All public
 *          access modes of MethodHandle and VarHandle satisfy the declaration
 *          requirements, and invocations through them use the call-site
 *          descriptor (with the declared return type of the access mode).
 * @run main SignaturePolymorphicModesTest
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.invoke.WrongMethodTypeException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class SignaturePolymorphicModesTest {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int staticValue = 5;

    static int add(int a, int b) { return a + b; }

    static void checkDeclaration(Class<?> owner, String name) throws Exception {
        Method m = owner.getMethod(name, Object[].class);
        check(m.getParameterTypes().length == 1
                && m.getParameterTypes()[0] == Object[].class,
                owner.getSimpleName() + "." + name + " has a single Object[] parameter");
        check(m.isVarArgs(), owner.getSimpleName() + "." + name + " has ACC_VARARGS");
        check(Modifier.isNative(m.getModifiers()),
                owner.getSimpleName() + "." + name + " has ACC_NATIVE");
        check(Modifier.isPublic(m.getModifiers()) && Modifier.isFinal(m.getModifiers()),
                owner.getSimpleName() + "." + name + " is public final");
    }

    public static void main(String[] args) throws Throwable {
        // MethodHandle.invokeExact and invoke.
        for (String name : new String[]{"invokeExact", "invoke"}) {
            checkDeclaration(MethodHandle.class, name);
            check(MethodHandle.class.getMethod(name, Object[].class).getReturnType() == Object.class,
                    "MethodHandle." + name + " returns Object");
        }

        // VarHandle access modes are all declared native varargs Object[].
        String[] modes = {
            "get", "set", "getVolatile", "setVolatile", "getOpaque", "setOpaque",
            "getAcquire", "setRelease", "compareAndSet", "compareAndExchange",
            "compareAndExchangeAcquire", "compareAndExchangeRelease",
            "weakCompareAndSetPlain", "weakCompareAndSet", "weakCompareAndSetAcquire",
            "weakCompareAndSetRelease", "getAndSet", "getAndSetAcquire", "getAndSetRelease",
            "getAndAdd", "getAndAddAcquire", "getAndAddRelease",
            "getAndBitwiseOr", "getAndBitwiseOrAcquire", "getAndBitwiseOrRelease"
        };
        for (String name : modes) {
            checkDeclaration(VarHandle.class, name);
            Class<?> rt = VarHandle.class.getMethod(name, Object[].class).getReturnType();
            if (name.startsWith("set")) {
                check(rt == void.class, "VarHandle." + name + " returns void");
            } else if (name.startsWith("compareAndSet") || name.startsWith("weakCompareAndSet")) {
                check(rt == boolean.class, "VarHandle." + name + " returns boolean");
            } else {
                check(rt == Object.class, "VarHandle." + name + " returns Object");
            }
        }

        // Behavior of the signature-polymorphic access modes on a static field.
        VarHandle vh = MethodHandles.lookup()
                .findStaticVarHandle(SignaturePolymorphicModesTest.class, "staticValue", int.class);
        check(((int) vh.get()) == 5, "VarHandle.get reads the static field");
        check(((int) vh.getOpaque()) == 5, "VarHandle.getOpaque reads the static field");
        vh.set(9);
        check(staticValue == 9, "VarHandle.set writes the static field");
        check(vh.compareAndSet(9, 11), "VarHandle.compareAndSet succeeds on expected value");
        check(staticValue == 11 && ((int) vh.getAndSet(12)) == 11,
                "VarHandle.getAndSet returns old and writes new");
        check(staticValue ==12, "static field holds the new value");

        // Wrong call-site arity is rejected by asType.
        boolean threw = false;
        try {
            Object r = vh.get(new Object[0]);
        } catch (WrongMethodTypeException e) {
            threw = true;
        }
        check(threw, "VarHandle.get with wrong arity throws WrongMethodTypeException");

        // MethodHandle.invoke adapts and invokeExact requires exact type.
        MethodHandle add = MethodHandles.lookup().findStatic(
                SignaturePolymorphicModesTest.class, "add",
                MethodType.methodType(int.class, int.class, int.class));
        Object r = add.invoke((Object) 3, (Object) 4);
        check(r instanceof Integer && ((Integer) r).intValue() == 7,
                "MethodHandle.invoke adapts arguments");
        check(((int) add.invokeExact(3, 4)) == 7, "MethodHandle.invokeExact exact type");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
