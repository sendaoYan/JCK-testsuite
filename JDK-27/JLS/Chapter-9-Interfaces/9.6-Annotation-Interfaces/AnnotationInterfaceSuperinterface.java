/*
 * @test
 * @summary JLS 9.6: the direct superinterface of an annotation interface is
 *          always java.lang.annotation.Annotation; java.lang.annotation.Annotation
 *          is not itself an annotation interface; and a subinterface of an
 *          annotation interface is not itself an annotation interface.
 * @run main AnnotationInterfaceSuperinterface
 */

import java.lang.annotation.Annotation;

@interface A {}

interface Sub extends A {}

public class AnnotationInterfaceSuperinterface {
    public static void main(String[] args) {
        if (A.class.getInterfaces().length != 1
                || A.class.getInterfaces()[0] != Annotation.class)
            throw new AssertionError("direct superinterface: "
                    + java.util.Arrays.toString(A.class.getInterfaces()));
        if (Annotation.class.isAnnotation())
            throw new AssertionError("Annotation is an annotation interface");
        if (!A.class.isAnnotation())
            throw new AssertionError("A is not an annotation interface");
        if (Sub.class.isAnnotation())
            throw new AssertionError("subinterface reported as annotation interface");
        if (!Sub.class.getInterfaces()[0].equals(A.class))
            throw new AssertionError("Sub superinterface");
        System.out.println("PASS");
    }
}
