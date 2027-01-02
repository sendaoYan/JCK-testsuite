/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): a TYPE_USE annotation is permitted on a
 *          receiver parameter, where only type contexts are available, and is
 *          attached to the receiver type rather than the method declaration.
 * @run main AnnotationTypeUseOnReceiverParameter
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Method;

public class AnnotationTypeUseOnReceiverParameter {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Target(ElementType.TYPE_USE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface TA {}

    void m(@TA AnnotationTypeUseOnReceiverParameter this) {}

    public static void main(String[] args) throws Exception {
        Method m = AnnotationTypeUseOnReceiverParameter.class.getDeclaredMethod("m");
        check(m.getAnnotation(TA.class) == null, "receiver annotation is not a method declaration annotation");
        AnnotatedType receiver = m.getAnnotatedReceiverType();
        check(receiver != null && receiver.getAnnotation(TA.class) != null,
              "TYPE_USE annotation attached to receiver type");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
