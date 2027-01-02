/*
 * @test
 * @summary JLS 19 (ClassType): the grammar allows a type annotation after
 *          PackageName . and after ClassOrInterfaceType . in a qualified type;
 *          the annotation applies to the simple type name that follows it.
 * @run main AnnotatedQualifiedType
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedParameterizedType;
import java.lang.reflect.AnnotatedType;
import java.util.List;

public class AnnotatedQualifiedType {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    @Target(ElementType.TYPE_USE) @Retention(RetentionPolicy.RUNTIME) @interface A {}

    static class Outer {
        static class Inner {}
    }

    java.util.@A List<String> f1;
    Outer.@A Inner f2;

    public static void main(String[] args) throws Exception {
        AnnotatedType t1 = AnnotatedQualifiedType.class.getDeclaredField("f1").getAnnotatedType();
        check(t1.getType().getTypeName().equals("java.util.List<java.lang.String>"),
              "f1 type is java.util.List<java.lang.String>");
        check(t1.getAnnotations().length == 1 && t1.getAnnotations()[0] instanceof A,
              "@A on qualified PackageName.List type");
        AnnotatedType arg = ((AnnotatedParameterizedType) t1).getAnnotatedActualTypeArguments()[0];
        check(arg.getType() == String.class && arg.getAnnotations().length == 0,
              "@A does not apply to type argument String");
        AnnotatedType t2 = AnnotatedQualifiedType.class.getDeclaredField("f2").getAnnotatedType();
        check(t2.getType() == Outer.Inner.class, "f2 type is Outer.Inner");
        check(t2.getAnnotations().length == 1 && t2.getAnnotations()[0] instanceof A,
              "@A on qualified Outer.Inner type");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
