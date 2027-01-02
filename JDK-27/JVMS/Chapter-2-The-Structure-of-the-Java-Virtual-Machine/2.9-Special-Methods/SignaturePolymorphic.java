/*
 * @test
 * @summary JVMS 2.9.3: MethodHandle.invokeExact, MethodHandle.invoke,
 *          VarHandle.get and VarHandle.set are signature polymorphic (single
 *          Object[] parameter, ACC_VARARGS and ACC_NATIVE).  invokeExact
 *          requires an exact call-site type, invoke adapts arguments via
 *          asType, and VarHandle access modes operate on their coordinate type.
 * @run main SignaturePolymorphic
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.lang.invoke.WrongMethodTypeException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class SignaturePolymorphic {
    static int passed = 0;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int add(int a, int b) { return a + b; }

    static class Holder {
        int value = 5;
    }

    public static void main(String[] args) throws Throwable {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle add = lookup.findStatic(SignaturePolymorphic.class, "add",
                MethodType.methodType(int.class, int.class, int.class));

        // Exact match: call site type (int,int)int equals the handle type.
        check(((int) add.invokeExact(3, 4)) == 7,
                "invokeExact with an exact signature returns the result");

        // Mismatched return type: (int,int)long vs (int,int)int must fail.
        boolean threw = false;
        try {
            long r = (long) add.invokeExact(3, 4);
        } catch (WrongMethodTypeException e) {
            threw = true;
        }
        check(threw, "invokeExact with a mismatched type throws WrongMethodTypeException");

        // invoke adapts the call-site type to the handle type via asType:
        // (Object,Object)Object -> unbox args, box the int result.
        Object viaInvoke = add.invoke((Object) 3, (Object) 4);
        check(viaInvoke instanceof Integer && ((Integer) viaInvoke).intValue() == 7,
                "invoke adapts arguments and result types");

        // invoke with arguments that cannot be converted throws WMTE.
        boolean invokeThrew = false;
        try {
            Object r = add.invoke("x", "y");
        } catch (WrongMethodTypeException e) {
            invokeThrew = true;
        }
        check(invokeThrew, "invoke with unconvertible arguments throws WrongMethodTypeException");

        // VarHandle.get/set are signature polymorphic too.
        VarHandle vh = lookup.findVarHandle(Holder.class, "value", int.class);
        Holder h = new Holder();
        check(((int) vh.get(h)) == 5, "VarHandle.get returns the field value");
        vh.set(h, 9);
        check(h.value == 9 && ((int) vh.get(h)) == 9, "VarHandle.set updates the field");

        boolean vhThrew = false;
        try {
            Object r = vh.get();
        } catch (WrongMethodTypeException e) {
            vhThrew = true;
        }
        check(vhThrew, "VarHandle.get with wrong arity throws WrongMethodTypeException");

        // Signature-polymorphic method declarations (JVMS 2.9.3): declared in
        // MethodHandle or VarHandle, single Object[] parameter, ACC_VARARGS
        // and ACC_NATIVE set.
        for (Class<?> owner : new Class<?>[]{MethodHandle.class, VarHandle.class}) {
            for (String name : new String[]{"invokeExact", "invoke", "get", "set"}) {
                if (owner == MethodHandle.class && (name.equals("get") || name.equals("set")))
                    continue;
                if (owner == VarHandle.class && (name.equals("invokeExact") || name.equals("invoke")))
                    continue;
                Method m = owner.getMethod(name, Object[].class);
                check(m.getParameterTypes().length == 1
                        && m.getParameterTypes()[0] == Object[].class,
                        owner.getSimpleName() + "." + name + " has a single Object[] parameter");
                check(m.isVarArgs(), owner.getSimpleName() + "." + name + " is ACC_VARARGS");
                check(Modifier.isNative(m.getModifiers()),
                        owner.getSimpleName() + "." + name + " is ACC_NATIVE");
            }
        }

        System.out.println("PASS (" + passed + " assertions)");
    }
}
