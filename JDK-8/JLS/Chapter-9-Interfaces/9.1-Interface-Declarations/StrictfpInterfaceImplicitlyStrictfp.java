/*
 * @test
 * @summary JLS 9.1.1.2 (Java SE 8): the strictfp modifier makes all float or
 *          double expressions in the interface FP-strict; all methods declared
 *          in the interface and all nested types are implicitly strictfp.
 *          (javac 8u372 does not set ACC_STRICT on the interface class itself
 *          or on abstract methods, but sets it on concrete methods of the
 *          interface and of nested types.)
 * @run main StrictfpInterfaceImplicitlyStrictfp
 */

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class StrictfpInterfaceImplicitlyStrictfp {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    strictfp interface StrictIface {
        double abstractMethod();
        default double defaultMethod() { return 1.5; }
        class NestedClass {
            double instanceMethod() { return 2.5; }
        }
        interface NestedIface {
            default double nestedDefault() { return 3.5; }
        }
    }

    static class Impl implements StrictIface {
        public double abstractMethod() { return 0.5; }
    }

    public static void main(String[] args) throws Exception {
        Method def = StrictIface.class.getMethod("defaultMethod");
        check(Modifier.isStrict(def.getModifiers()),
              "default method of strictfp interface is implicitly strictfp");

        Method nestedInstance = StrictIface.NestedClass.class.getDeclaredMethod("instanceMethod");
        check(Modifier.isStrict(nestedInstance.getModifiers()),
              "method of nested class is implicitly strictfp");

        Constructor<?> nestedCtor = StrictIface.NestedClass.class.getDeclaredConstructor();
        check(Modifier.isStrict(nestedCtor.getModifiers()),
              "constructor of nested class is implicitly strictfp");

        Method nestedDefault = StrictIface.NestedIface.class.getMethod("nestedDefault");
        check(Modifier.isStrict(nestedDefault.getModifiers()),
              "default method of nested interface is implicitly strictfp");

        StrictIface impl = new Impl();
        check(impl.abstractMethod() == 0.5, "implementation dispatch");
        check(impl.defaultMethod() == 1.5, "default method dispatch");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
