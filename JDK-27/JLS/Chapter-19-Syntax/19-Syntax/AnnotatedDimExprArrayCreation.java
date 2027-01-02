/*
 * @test
 * @summary JLS 19 (DimExpr): each dimension expression in an array creation
 *          expression may be preceded by a type annotation; both a dimension
 *          with an expression and a dimension without an expression may carry
 *          annotations.
 * @run main AnnotatedDimExprArrayCreation
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public class AnnotatedDimExprArrayCreation {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Target(ElementType.TYPE_USE) @Retention(RetentionPolicy.RUNTIME) @interface A {}

    public static void main(String[] args) {
        int[] a = new int @A [3];
        a[2] = 9;
        check(a.length == 3 && a[2] == 9, "annotated single dimension expression");
        int[][] b = new int @A [2] @A [];
        check(b.length == 2 && b[0] == null,
              "annotated dimension expression followed by annotated empty dimension");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
