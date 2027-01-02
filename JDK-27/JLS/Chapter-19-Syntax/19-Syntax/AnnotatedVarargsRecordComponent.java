/*
 * @test
 * @summary JLS 19 (VariableArityRecordComponent): the annotation between the
 *          component's unann type and the ellipsis is a type annotation on the
 *          array type of the variable arity record component.
 * @run main AnnotatedVarargsRecordComponent
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedArrayType;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.RecordComponent;

public class AnnotatedVarargsRecordComponent {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Target(ElementType.TYPE_USE) @Retention(RetentionPolicy.RUNTIME) @interface A {}

    record R(int @A ... xs) {}

    public static void main(String[] args) throws Exception {
        R r = new R(1, 2, 3);
        check(r.xs().length == 3 && r.xs()[1] == 2, "varargs record component value");
        RecordComponent rc = R.class.getRecordComponents()[0];
        check(rc.getName().equals("xs") && rc.getType() == int[].class,
              "component type is int[]");
        AnnotatedType at = rc.getAnnotatedType();
        check(at instanceof AnnotatedArrayType, "component annotated type is an array type");
        AnnotatedArrayType aat = (AnnotatedArrayType) at;
        check(aat.getAnnotations().length == 1 && aat.getAnnotations()[0] instanceof A,
              "@A on the array type of the varargs component");
        AnnotatedType comp = aat.getAnnotatedGenericComponentType();
        check(comp.getType() == int.class && comp.getAnnotations().length == 0,
              "element type int has no annotation");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
