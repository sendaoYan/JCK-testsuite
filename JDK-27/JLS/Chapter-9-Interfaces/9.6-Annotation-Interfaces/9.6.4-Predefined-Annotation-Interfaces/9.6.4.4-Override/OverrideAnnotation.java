/*
 * @test
 * @summary JLS 9.6.4.4: the Override annotation marks a method that overrides or
 *          implements a supertype method; it has no effect on execution. It is
 *          legal on a method redeclaring a public Object method in an interface,
 *          on a record accessor, and on a method implementing a default method.
 * @run main OverrideAnnotation
 */

public class OverrideAnnotation {
    static class Base {
        int value() { return 1; }
    }

    static class Sub extends Base {
        @Override
        int value() { return 2; }
    }

    interface WithDefault {
        default int value() { return 10; }
    }

    static class ImplWithDefault implements WithDefault {
        @Override
        public int value() { return 11; }
    }

    record Point(int x) {
        @Override
        public int x() { return x; }
    }

    interface DeclaresObjectMethod {
        @Override
        int hashCode();   // legal: redeclares a public Object method
    }

    public static void main(String[] args) {
        if (new Sub().value() != 2) throw new AssertionError("override");
        if (new ImplWithDefault().value() != 11)
            throw new AssertionError("override of default method");
        if (new Point(3).x() != 3)
            throw new AssertionError("override of record accessor");
        System.out.println("PASS");
    }
}
