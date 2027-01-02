/*
 * @test
 * @summary JLS 9.7.3 (Java SE 8): an array-valued single element may be written
 *          with or without braces, and a single-element annotation may be used
 *          on a type with multiple elements when one is named value and the
 *          rest have defaults.
 * @run main SingleElementAnnotationArrayValue
 */

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class SingleElementAnnotationArrayValue {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface E { String[] value(); }

    @Retention(RetentionPolicy.RUNTIME)
    @interface Multi { int value(); int y() default 1; }

    @E({"a"}) static class Braced {}
    @E("a") static class Unbraced {}
    @Multi(5) static class MultiUse {}

    public static void main(String[] args) {
        String[] b = Braced.class.getAnnotation(E.class).value();
        check(b.length == 1 && "a".equals(b[0]), "array-valued single element with braces");
        String[] u = Unbraced.class.getAnnotation(E.class).value();
        check(u.length == 1 && "a".equals(u[0]), "array-valued single element without braces");
        Multi m = MultiUse.class.getAnnotation(Multi.class);
        check(m.value() == 5 && m.y() == 1,
              "single-element shorthand for type with value element and defaulted element");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
