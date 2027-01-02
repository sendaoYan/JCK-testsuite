/*
 * @test
 * @summary JLS 8.1.1.2: a sealed class may be extended by its permitted direct
 *          subclasses, which must declare final, sealed, or non-sealed.
 * @run main SealedHierarchy
 */
import java.lang.reflect.Modifier;

sealed class Shape permits Circle, Square {}

final class Circle extends Shape {}

non-sealed class Square extends Shape {}

public class SealedHierarchy {
    public static void main(String[] args) {
        Shape c = new Circle();
        Shape s = new Square();
        if (c.getClass() != Circle.class) throw new AssertionError("c is not a Circle");
        if (s.getClass() != Square.class) throw new AssertionError("s is not a Square");
        if (!Shape.class.isSealed()) throw new AssertionError("Shape must be sealed");
        if (!Modifier.isFinal(Circle.class.getModifiers()))
            throw new AssertionError("Circle must be final");
        // Square is a permitted subclass of sealed Shape, so it is non-sealed:
        // neither final nor sealed itself.
        if (Modifier.isFinal(Square.class.getModifiers()) || Square.class.isSealed()
                || Square.class.getPermittedSubclasses() != null)
            throw new AssertionError("Square must be non-sealed");
        System.out.println("PASS");
    }
}
