/*
 * @test
 * @summary JLS 9.1.1.4: a sealed interface limits its direct subclasses and
 *          subinterfaces to those named in a permits clause.
 * @run main SealedInterfaceHierarchy
 */

import java.util.Arrays;
import java.util.List;

sealed interface Shape permits Circle, Square {}

final class Circle implements Shape {}
final class Square implements Shape {}

public class SealedInterfaceHierarchy {
    public static void main(String[] args) {
        if (!Shape.class.isSealed())
            throw new AssertionError("Shape is not sealed");
        Class<?>[] permitted = Shape.class.getPermittedSubclasses();
        if (permitted == null || permitted.length != 2)
            throw new AssertionError("permitted subclasses: "
                    + (permitted == null ? "null" : permitted.length));
        List<Class<?>> list = Arrays.asList(permitted);
        if (!list.contains(Circle.class) || !list.contains(Square.class))
            throw new AssertionError("permitted subclasses: " + list);
        System.out.println("PASS");
    }
}
