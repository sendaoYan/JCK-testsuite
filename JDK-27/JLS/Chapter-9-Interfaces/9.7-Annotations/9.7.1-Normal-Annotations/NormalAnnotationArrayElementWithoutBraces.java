/*
 * @test
 * @summary JLS 9.7.1: if the element type is an array type, it is not required
 *          to use curly braces to specify the element value; the element value
 *          becomes an array value whose sole element is the element value.
 * @run main NormalAnnotationArrayElementWithoutBraces
 */

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

public class NormalAnnotationArrayElementWithoutBraces {
    @Retention(RetentionPolicy.RUNTIME)
    @interface R {
        String[] s();
    }

    @R(s = "a")
    static class C {}

    public static void main(String[] args) {
        String[] s = C.class.getAnnotation(R.class).s();
        if (s == null || s.length != 1 || !"a".equals(s[0]))
            throw new AssertionError("value: " + java.util.Arrays.toString(s));
        System.out.println("PASS");
    }
}
