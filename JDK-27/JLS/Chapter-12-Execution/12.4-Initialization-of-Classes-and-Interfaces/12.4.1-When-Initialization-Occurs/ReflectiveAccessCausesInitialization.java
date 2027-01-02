/*
 * @test
 * @summary JLS 12.4.1: invocation of certain reflective methods in class Class
 *          and in package java.lang.reflect also causes class initialization
 *          (Method.invoke on a static method, Constructor.newInstance, and
 *          Field.get on a static field).
 * @run main ReflectiveAccessCausesInitialization
 */

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class ReflectiveAccessCausesInitialization {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Tracker {
        static boolean methodInit;
        static boolean ctorInit;
        static boolean fieldInit;
    }

    static class HasStaticMethod {
        static {
            Tracker.methodInit = true;
        }

        static void touch() {}
    }

    static class HasCtor {
        static {
            Tracker.ctorInit = true;
        }

        HasCtor() {}
    }

    static class HasStaticField {
        static {
            Tracker.fieldInit = true;
        }

        static int value = 5;
    }

    public static void main(String[] args) throws Exception {
        ClassLoader cl = ReflectiveAccessCausesInitialization.class.getClassLoader();

        Class<?> m = Class.forName("ReflectiveAccessCausesInitialization$HasStaticMethod", false, cl);
        check(!Tracker.methodInit, "HasStaticMethod loaded without initialization");
        Method touch = m.getDeclaredMethod("touch");
        touch.invoke(null);
        check(Tracker.methodInit, "Method.invoke on a static method initializes the class");

        Class<?> c = Class.forName("ReflectiveAccessCausesInitialization$HasCtor", false, cl);
        check(!Tracker.ctorInit, "HasCtor loaded without initialization");
        Constructor<?> ctor = c.getDeclaredConstructor();
        ctor.newInstance();
        check(Tracker.ctorInit, "Constructor.newInstance initializes the class");

        Class<?> f = Class.forName("ReflectiveAccessCausesInitialization$HasStaticField", false, cl);
        check(!Tracker.fieldInit, "HasStaticField loaded without initialization");
        Field value = f.getDeclaredField("value");
        check(value.getInt(null) == 5, "reflective static field read");
        check(Tracker.fieldInit, "Field.get on a static field initializes the class");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
