/*
 * @test
 * @summary JLS 8.1.6: when a sealed class lacks a permits clause, its permitted
 *          direct subclasses are inferred as the classes in the same compilation
 *          unit that specify it as their direct superclass.
 * @run main SealedPermitsInferred
 */
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

sealed class Shape {}
final class Circle extends Shape {}
non-sealed class Square extends Shape {}

public class SealedPermitsInferred {
    public static void main(String[] args) {
        Shape c = new Circle();
        Shape s = new Square();
        if (c.getClass() != Circle.class) throw new AssertionError("c is not a Circle");
        if (s.getClass() != Square.class) throw new AssertionError("s is not a Square");
        if (!Modifier.isFinal(Circle.class.getModifiers()))
            throw new AssertionError("Circle must be final");
        // Square is a permitted subclass of sealed Shape, so it is non-sealed:
        // neither final nor sealed itself.
        if (Modifier.isFinal(Square.class.getModifiers()) || Square.class.isSealed()
                || Square.class.getPermittedSubclasses() != null)
            throw new AssertionError("Square must be non-sealed");
        Class<?>[] permitted = Shape.class.getPermittedSubclasses();
        if (permitted == null) throw new AssertionError("Shape has no permitted subclasses");
        Set<Class<?>> set = new HashSet<>(Arrays.asList(permitted));
        if (set.size() != 2 || !set.contains(Circle.class) || !set.contains(Square.class))
            throw new AssertionError("inferred permitted subclasses = " + set);
        System.out.println("PASS");
    }
}
