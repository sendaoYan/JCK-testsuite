/*
 * @test
 * @summary JLS 9.7.1 (Java SE 8): if an annotation element type is an array
 *          type, curly braces are not required to specify the element value;
 *          a single value without braces denotes an array whose sole element
 *          is that value.
 * @run main AnnotationArrayValueWithoutBraces
 */

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class AnnotationArrayValueWithoutBraces {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Retention(RetentionPolicy.RUNTIME)
    @interface A {
        int[] v();
        String[] s();
    }

    @A(v = 1, s = "a")
    static class C {}

    public static void main(String[] args) {
        A a = C.class.getAnnotation(A.class);
        check(a.v().length == 1 && a.v()[0] == 1, "int array element without braces");
        check(a.s().length == 1 && a.s()[0].equals("a"), "String array element without braces");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
