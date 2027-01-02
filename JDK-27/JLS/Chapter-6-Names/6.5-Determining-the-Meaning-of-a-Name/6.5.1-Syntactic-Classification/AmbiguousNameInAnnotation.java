/*
 * @test
 * @summary JLS 6.5.1: a name in the default value clause of an annotation
 *          element declaration and to the right of "=" in an element-value pair
 *          is classified as an AmbiguousName and reclassified as an
 *          ExpressionName when a field of that name is in scope.
 * @run main AmbiguousNameInAnnotation
 */

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@interface A {
    int V = 5;
    int v() default V;   // V reclassified as ExpressionName denoting A.V
}

public class AmbiguousNameInAnnotation {
    static final int V = 7;

    @A(v = V)            // V reclassified as ExpressionName denoting AmbiguousNameInAnnotation.V
    void m() {}

    public static void main(String[] args) throws Exception {
        Object def = A.class.getDeclaredMethod("v").getDefaultValue();
        if (!Integer.valueOf(5).equals(def)) {
            throw new AssertionError("default value " + def);
        }
        A a = AmbiguousNameInAnnotation.class.getDeclaredMethod("m").getAnnotation(A.class);
        if (a == null || a.v() != 7) {
            throw new AssertionError("element-value pair V");
        }
        System.out.println("PASS");
    }
}
