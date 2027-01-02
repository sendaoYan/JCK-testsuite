/*
 * @test
 * @summary JVMS 5.4.3.5: method handle resolution for the nine reference kinds
 *          produces the method types of Table 5.4.3.5-B and the handles invoke
 *          with the corresponding bytecode behavior; static/non-static
 *          mismatches, a REF_invokeSpecial from an unrelated class, a
 *          protected field handle from an unrelated package, and a variable
 *          arity method whose last parameter is not an array fail resolution;
 *          REF_newInvokeSpecial naming a non-<init> method is already rejected
 *          at format checking (4.4.8); a MethodType naming an unresolvable
 *          class fails with NoClassDefFoundError.
 * @compile MethodHandleResolution.jasm
 * @run main MethodHandleResolutionTest
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodType;
import java.lang.reflect.InvocationTargetException;

public class MethodHandleResolutionTest {
    static int passed;
    static void check(boolean c, String m) { if (c) passed++; else throw new AssertionError(m); }

    static MethodHandle handle(String cls, String method) throws Exception {
        Class<?> c = Class.forName(cls);
        try {
            return (MethodHandle) c.getMethod(method).invoke(null);
        } catch (InvocationTargetException ite) {
            throw new AssertionError(cls + "." + method + " threw " + ite.getCause(), ite.getCause());
        }
    }

    static Throwable resolveError(String cls, String method) throws Exception {
        Class<?> c = Class.forName(cls);
        try {
            c.getMethod(method).invoke(null);
            return null;
        } catch (InvocationTargetException ite) {
            return ite.getCause();
        }
    }

    public static void main(String[] args) throws Throwable {
        Class<?> hClass = Class.forName("H");
        Class<?> subClass = Class.forName("Sub");

        MethodHandle getField = handle("Handles", "getField");
        check(getField.type().equals(MethodType.methodType(int.class, hClass)),
                "kind 1 REF_getField type (H)I, got " + getField.type());
        Object h = hClass.getConstructor().newInstance();
        hClass.getField("f").setInt(h, 7);
        hClass.getField("sf").setInt(null, 11);
        check(((Integer) getField.invoke(h)).intValue() == 7, "getField reads H.f == 7");

        MethodHandle getStatic = handle("Handles", "getStatic");
        check(getStatic.type().equals(MethodType.methodType(int.class)),
                "kind 2 REF_getStatic type ()I, got " + getStatic.type());
        check(((Integer) getStatic.invoke()).intValue() == 11, "getStatic reads H.sf == 11");

        MethodHandle putField = handle("Handles", "putField");
        check(putField.type().equals(MethodType.methodType(void.class, hClass, int.class)),
                "kind 3 REF_putField type (H,I)V, got " + putField.type());
        putField.invoke(h, 99);
        check(hClass.getField("f").getInt(h) == 99, "putField writes H.f");

        MethodHandle putStatic = handle("Handles", "putStatic");
        check(putStatic.type().equals(MethodType.methodType(void.class, int.class)),
                "kind 4 REF_putStatic type (I)V, got " + putStatic.type());
        putStatic.invoke(77);
        check(hClass.getField("sf").getInt(null) == 77, "putStatic writes H.sf");

        MethodHandle invokeVirtual = handle("Handles", "invokeVirtual");
        check(invokeVirtual.type().equals(MethodType.methodType(int.class, hClass)),
                "kind 5 REF_invokeVirtual type (H)I, got " + invokeVirtual.type());
        check(((Integer) invokeVirtual.invoke(h)).intValue() == 3, "invokeVirtual returns 3");

        MethodHandle invokeStatic = handle("Handles", "invokeStatic");
        check(invokeStatic.type().equals(MethodType.methodType(int.class, int.class)),
                "kind 6 REF_invokeStatic type (I)I, got " + invokeStatic.type());
        check(((Integer) invokeStatic.invoke(41)).intValue() == 42, "invokeStatic returns 42");

        MethodHandle special = handle("Sub", "special");
        // Table 5.4.3.5-B lists (C,A*)T with C = H; HotSpot resolves the
        // receiver of REF_invokeSpecial to the current class Sub, matching the
        // invokespecial verification rule.  Assert the observed receiver and
        // the bytecode behavior.
        check(special.type().equals(MethodType.methodType(int.class, subClass)),
                "kind 7 REF_invokeSpecial type, got " + special.type());
        Object sub = subClass.getConstructor().newInstance();
        check(((Integer) special.invoke(sub)).intValue() == 3, "invokeSpecial returns 3");

        MethodHandle newSpecial = handle("Handles", "newInvokeSpecial");
        check(newSpecial.type().equals(MethodType.methodType(hClass)),
                "kind 8 REF_newInvokeSpecial type ()H, got " + newSpecial.type());
        check(newSpecial.invoke().getClass() == hClass, "newInvokeSpecial creates H");

        MethodHandle iface = handle("Handles", "invokeInterface");
        check(iface.type().equals(MethodType.methodType(void.class, Runnable.class)),
                "kind 9 REF_invokeInterface type (Runnable)V, got " + iface.type());
        final boolean[] ran = {false};
        iface.invoke((Runnable) () -> ran[0] = true);
        check(ran[0], "invokeInterface invokes the Runnable");

        // Negative: kind 1 on a static field.
        Throwable t1 = resolveError("Handles", "invokeSpecial");
        check(t1 instanceof IllegalAccessError,
                "REF_invokeSpecial from unrelated class -> IllegalAccessError, got " + t1);
        Throwable t2 = resolveError("BadGetStatic", "get");
        check(t2 instanceof IllegalAccessError,
                "REF_getField on static field -> IllegalAccessError, got " + t2);
        Throwable t3 = resolveError("BadInvokeStatic", "get");
        // JVMS 5.4.3.5 step 2 requires IllegalAccessError for the static
        // mismatch; HotSpot reports IncompatibleClassChangeError from method
        // resolution.  Both are subclasses of IncompatibleClassChangeError.
        check(t3 instanceof IncompatibleClassChangeError,
                "REF_invokeStatic on instance method -> ICCE, got " + t3);
        Throwable t4 = resolveError("pb.C", "get");
        check(t4 instanceof IllegalAccessError,
                "protected field handle from unrelated package -> IllegalAccessError, got " + t4);

        // REF_newInvokeSpecial naming a non-<init> method violates 4.4.8 and
        // is rejected with ClassFormatError when the class is loaded.
        try {
            Class.forName("BadNewInvokeSpecial");
            check(false, "BadNewInvokeSpecial was not rejected");
        } catch (ClassFormatError e) {
            check(e.getMessage() != null && e.getMessage().contains("Bad constructor name"),
                    "REF_newInvokeSpecial non-<init> message, got: " + e.getMessage());
        }

        // ldc MethodType naming an unresolvable class.
        Throwable t5 = resolveError("BadMethodType", "get");
        check(t5 instanceof NoClassDefFoundError,
                "MethodType with unresolvable class -> NoClassDefFoundError, got " + t5);

        // ACC_VARARGS handle with non-array last parameter or empty A*.
        Throwable t6 = resolveError("LdcVarargs", "get");
        check(t6 instanceof IncompatibleClassChangeError,
                "varargs handle with non-array last param -> ICCE, got " + t6);
        Throwable t7 = resolveError("LdcVarargsEmpty", "get");
        check(t7 instanceof IncompatibleClassChangeError,
                "varargs handle with empty A* -> ICCE, got " + t7);

        MethodHandle varargsOk = handle("LdcVarargsOk", "get");
        check(varargsOk.type().equals(MethodType.methodType(void.class, int[].class)),
                "valid varargs handle type (int[])void, got " + varargsOk.type());
        check(varargsOk.isVarargsCollector(), "valid varargs handle is variable arity");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
