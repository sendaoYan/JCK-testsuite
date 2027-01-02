/*
 * @test
 * @summary JLS 9.7.5 (Java SE 8): one annotation of a repeatable annotation type
 *          together with one explicit container annotation is legal; with only
 *          one base annotation no implicit container is declared.
 * @run main RepeatableOnePlusContainerAllowed
 */

import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class RepeatableOnePlusContainerAllowed {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Repeatable(FC.class)
    @interface F { int v(); }

    @Retention(RetentionPolicy.RUNTIME)
    @interface FC { F[] value(); }

    @F(v=1) @FC({@F(v=2)}) static class OnePlusContainer {}
    @F(v=1) static class Single {}
    @F(v=1) @F(v=2) static class Repeated {}

    static boolean hasValue(F[] fs, int v) {
        for (F f : fs) if (f.v() == v) return true;
        return false;
    }

    public static void main(String[] args) {
        FC c = OnePlusContainer.class.getAnnotation(FC.class);
        check(c != null && c.value().length == 1 && c.value()[0].v() == 2,
              "explicit container annotation kept as written");
        F[] all = OnePlusContainer.class.getAnnotationsByType(F.class);
        check(all.length == 2 && hasValue(all, 1) && hasValue(all, 2),
              "one base annotation plus container element both visible");

        check(Single.class.getAnnotation(FC.class) == null,
              "single @F does not declare an implicit container annotation");
        F[] one = Single.class.getAnnotationsByType(F.class);
        check(one.length == 1 && one[0].v() == 1, "single @F visible via getAnnotationsByType");

        FC rc = Repeated.class.getAnnotation(FC.class);
        check(rc != null && rc.value().length == 2, "repeated @F gets an implicit container");
        check(Repeated.class.getAnnotationsByType(F.class).length == 2,
              "repeated @F values visible via getAnnotationsByType");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
