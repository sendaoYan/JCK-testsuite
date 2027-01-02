/*
 * @test
 * @summary JLS 8.9.3: the implicitly declared public static final field for an
 *          enum constant has the same annotations as the enum constant.
 * @run main EnumConstantAnnotationsPropagate
 */
import java.lang.reflect.Field;

public class EnumConstantAnnotationsPropagate {
    enum E {
        @Deprecated A,
        B
    }

    public static void main(String[] args) throws Exception {
        Field a = E.class.getField("A");
        Field b = E.class.getField("B");
        if (!a.isAnnotationPresent(Deprecated.class))
            throw new AssertionError("annotation on constant must propagate to implicit field");
        if (b.isAnnotationPresent(Deprecated.class))
            throw new AssertionError("B must not be annotated");
        System.out.println("PASS");
    }
}
