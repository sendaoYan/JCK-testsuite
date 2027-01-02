/*
 * @test
 * @summary JLS 9.7.5: one annotation of a repeatable annotation interface A
 *          together with one explicit container annotation is legal; no
 *          container annotation is implicitly declared.
 * @run main MultipleAnnotationsOnePlusContainer
 */

import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class MultipleAnnotationsOnePlusContainer {
    @Retention(RetentionPolicy.RUNTIME)
    @Repeatable(C.class)
    @interface A {
        int v();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface C {
        A[] value();
    }

    @A(v = 1) @C({@A(v = 2)})
    static class Z {}

    public static void main(String[] args) {
        C c = Z.class.getAnnotation(C.class);
        if (c == null || c.value().length != 1 || c.value()[0].v() != 2)
            throw new AssertionError("container annotation");
        A[] as = Z.class.getAnnotationsByType(A.class);
        boolean saw1 = false, saw2 = false;
        for (A a : as) {
            if (a.v() == 1) saw1 = true;
            if (a.v() == 2) saw2 = true;
        }
        if (!saw1 || !saw2)
            throw new AssertionError("base annotations: " + as.length);
        System.out.println("PASS");
    }
}
