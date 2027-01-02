/*
 * @test
 * @summary JLS 10.1 / 10.2: each bracket pair in an array type may be annotated
 *          by a type annotation; an annotation applies to the bracket pair (or
 *          ellipsis) that follows it. In a type written with two annotated
 *          bracket pairs, the first bracket pair's annotation denotes the
 *          outermost array type and the second the component array type; the
 *          array-typed formal parameter declarations with two bracket pairs
 *          and with one bracket pair plus an annotated ellipsis have the same
 *          annotated array type.
 * @run main ArrayTypeBracketAnnotations
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedArrayType;
import java.lang.reflect.AnnotatedType;
import java.util.Arrays;

public class ArrayTypeBracketAnnotations {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    @Target(ElementType.TYPE_USE) @Retention(RetentionPolicy.RUNTIME) @interface A {}
    @Target(ElementType.TYPE_USE) @Retention(RetentionPolicy.RUNTIME) @interface B {}

    int @A [] @B [] f;

    void m(int @A [] @B [] x) {}
    void n(int @A [] @B ... y) {}

    public static void main(String[] args) throws Exception {
        AnnotatedType ft = ArrayTypeBracketAnnotations.class
                .getDeclaredField("f").getAnnotatedType();
        check(ft.getType() == int[][].class, "field type is int[][]");
        AnnotatedArrayType outer = (AnnotatedArrayType) ft;
        // The first bracket pair follows @A and denotes the outermost array type.
        check(outer.getAnnotations().length == 1 && outer.getAnnotations()[0] instanceof A,
              "outer bracket pair carries @A: " + Arrays.toString(outer.getAnnotations()));
        AnnotatedArrayType inner = (AnnotatedArrayType) outer.getAnnotatedGenericComponentType();
        check(inner.getAnnotations().length == 1 && inner.getAnnotations()[0] instanceof B,
              "inner bracket pair carries @B: " + Arrays.toString(inner.getAnnotations()));
        AnnotatedType element = inner.getAnnotatedGenericComponentType();
        check(element.getAnnotations().length == 0, "element type int carries no annotation");

        AnnotatedType[] mp = ArrayTypeBracketAnnotations.class
                .getDeclaredMethod("m", int[][].class).getAnnotatedParameterTypes();
        AnnotatedType[] np = ArrayTypeBracketAnnotations.class
                .getDeclaredMethod("n", int[][].class).getAnnotatedParameterTypes();
        check(mp[0].equals(np[0]), "m and n parameter annotated types are equal");
        AnnotatedArrayType mOuter = (AnnotatedArrayType) mp[0];
        check(mOuter.getAnnotations().length == 1 && mOuter.getAnnotations()[0] instanceof A,
              "m parameter outer bracket carries @A");
        AnnotatedArrayType mInner = (AnnotatedArrayType) mOuter.getAnnotatedGenericComponentType();
        check(mInner.getAnnotations().length == 1 && mInner.getAnnotations()[0] instanceof B,
              "m parameter inner bracket carries @B");
        AnnotatedArrayType nOuter = (AnnotatedArrayType) np[0];
        check(nOuter.getAnnotations().length == 1 && nOuter.getAnnotations()[0] instanceof A,
              "n ellipsis (outermost) carries @A");
        AnnotatedArrayType nInner = (AnnotatedArrayType) nOuter.getAnnotatedGenericComponentType();
        check(nInner.getAnnotations().length == 1 && nInner.getAnnotations()[0] instanceof B,
              "n inner bracket carries @B");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
