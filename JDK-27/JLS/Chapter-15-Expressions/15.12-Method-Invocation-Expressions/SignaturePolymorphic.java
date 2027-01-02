/*
 * @test
 * @summary JLS 15.12.3: the compile-time result of an invocation of a
 *          signature polymorphic method (MethodHandle.invokeExact/invoke) is
 *          determined by context: void for an expression statement, the
 *          erasure of the cast type when the operand of a cast, and Object
 *          otherwise. A null literal argument is treated as having type
 *          Void. The run-time invocation type is matched against the method
 *          handle type; a mismatch throws WrongMethodTypeException.
 * @run main SignaturePolymorphic
 */

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.WrongMethodTypeException;

public class SignaturePolymorphic {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static String hello() { return "hello"; }
    static String id(String x) { return x; }

    public static void main(String[] args) throws Throwable {
        MethodHandles.Lookup lookup = MethodHandles.lookup();
        MethodHandle mh = lookup.findStatic(SignaturePolymorphic.class, "hello",
                MethodType.methodType(String.class));

        // cast operand: compile-time result is the erasure of the cast type
        String s = (String) mh.invokeExact();
        check("hello".equals(s), "cast result ()String matches the handle type");

        // invoke is signature polymorphic too, but adapts the return to Object
        Object o = mh.invoke();
        check("hello".equals(o), "mh.invoke() returns Object");

        // otherwise compile-time result is Object: ()Object vs ()String mismatch
        boolean wmte = false;
        try {
            Object o2 = mh.invokeExact();
            throw new AssertionError("expected WrongMethodTypeException: " + o2);
        } catch (WrongMethodTypeException e) {
            wmte = true;
        }
        check(wmte, "uncast invokeExact has compile-time result Object");

        // expression statement: compile-time result is void, ()void vs ()String
        wmte = false;
        try {
            mh.invokeExact();
            throw new AssertionError("expected WrongMethodTypeException");
        } catch (WrongMethodTypeException e) {
            wmte = true;
        }
        check(wmte, "expression-statement invokeExact has compile-time result void");

        MethodHandle mh2 = lookup.findStatic(SignaturePolymorphic.class, "id",
                MethodType.methodType(String.class, String.class));
        // null literal is treated as Void -> (Void)String vs (String)String
        wmte = false;
        try {
            mh2.invokeExact(null);
            throw new AssertionError("expected WrongMethodTypeException for null literal");
        } catch (WrongMethodTypeException e) {
            wmte = true;
        }
        check(wmte, "null literal argument is treated as Void");
        // a cast null has type String and matches
        String r = (String) mh2.invokeExact((String) null);
        check(r == null, "(String) null matches the String parameter");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
