/*
 * @test
 * @summary JLS 8.9.2: in an enum declaration, a constructor with no access
 *          modifiers is private, and an implicitly declared default constructor
 *          is private.
 * @run main EnumConstructorImplicitlyPrivate
 */
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;

public class EnumConstructorImplicitlyPrivate {
    enum WithCtor { A; WithCtor() {} }
    enum DefaultCtor { A }

    public static void main(String[] args) {
        Constructor<?>[] c1 = WithCtor.class.getDeclaredConstructors();
        if (c1.length != 1) throw new AssertionError("expected one constructor: " + c1.length);
        if (!Modifier.isPrivate(c1[0].getModifiers()))
            throw new AssertionError("constructor without access modifier must be private");
        Constructor<?>[] c2 = DefaultCtor.class.getDeclaredConstructors();
        if (c2.length != 1) throw new AssertionError("expected one default constructor: " + c2.length);
        if (!Modifier.isPrivate(c2[0].getModifiers()))
            throw new AssertionError("default constructor must be private");
        System.out.println("PASS");
    }
}
