/*
 * @test
 * @summary JLS 9.7.4: for an annotation before a constructor declaration, the
 *          closest type is the type of the newly constructed object, namely the
 *          fully qualified name of the type immediately enclosing the
 *          constructor declaration.
 * @run main WhereAnnotationsConstructorType
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Constructor;

public class WhereAnnotationsConstructorType {
    @Target(ElementType.TYPE_USE)
    @Retention(RetentionPolicy.RUNTIME)
    @interface Foo {}

    @Foo
    WhereAnnotationsConstructorType() {}

    public static void main(String[] args) throws Exception {
        Constructor<?> c = WhereAnnotationsConstructorType.class.getDeclaredConstructor();
        if (c.getAnnotatedReturnType().getAnnotation(Foo.class) == null)
            throw new AssertionError("@Foo not on constructed object's type");
        System.out.println("PASS");
    }
}
