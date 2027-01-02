/*
 * @test
 * @summary JLS 9.7.5: multiple annotations of a repeatable annotation interface
 *          need not be consecutive; their left-to-right order is preserved by
 *          getAnnotationsByType.
 * @run main MultipleAnnotationsNonConsecutive
 */

import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class MultipleAnnotationsNonConsecutive {
    @Retention(RetentionPolicy.RUNTIME)
    @Repeatable(C.class)
    @interface A {
        int value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface C {
        A[] value();
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface B {}

    @A(1) @B @A(2)
    static class X {}

    public static void main(String[] args) {
        A[] as = X.class.getAnnotationsByType(A.class);
        if (as.length != 2 || as[0].value() != 1 || as[1].value() != 2)
            throw new AssertionError("order: " + as.length);
        if (X.class.getAnnotation(B.class) == null)
            throw new AssertionError("@B missing");
        System.out.println("PASS");
    }
}
