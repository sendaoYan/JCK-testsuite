/*
 * @test
 * @summary JLS 8.9: an enum class is implicitly sealed if a constant has a class
 *          body; its permitted direct subclasses are the anonymous classes
 *          implicitly declared by the constants that have a class body.
 * @run main EnumImplicitlySealedReflection
 */
import java.lang.reflect.Modifier;

public class EnumImplicitlySealedReflection {
    enum Op {
        PLUS {
            int apply(int a, int b) { return a + b; }
        },
        MINUS {
            int apply(int a, int b) { return a - b; }
        };
        abstract int apply(int a, int b);
    }

    public static void main(String[] args) {
        if (!Op.class.isSealed())
            throw new AssertionError("enum with constant bodies is implicitly sealed");
        if (Modifier.isFinal(Op.class.getModifiers()))
            throw new AssertionError("enum with constant bodies is not final");
        Class<?>[] permitted = Op.class.getPermittedSubclasses();
        if (permitted == null || permitted.length != 2)
            throw new AssertionError("expected two permitted subclasses");
        for (Class<?> c : permitted) {
            if (!c.isAnonymousClass()) throw new AssertionError("permitted subclass must be anonymous: " + c);
            if (c.getSuperclass() != Op.class) throw new AssertionError("superclass must be Op");
        }
        if (Op.PLUS.apply(2, 3) != 5 || Op.MINUS.apply(5, 2) != 3)
            throw new AssertionError("constant body behavior");
        System.out.println("PASS");
    }
}
