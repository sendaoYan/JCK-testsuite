/*
 * @test
 * @summary JLS 9.8 (Java SE 8): the four kinds of functional interface type are
 *          the type of a non-generic functional interface, a parameterization of
 *          a generic functional interface, a raw type, and an intersection type
 *          that induces a notional functional interface.
 * @run main FunctionalInterfaceTypeKinds
 */

import java.io.Serializable;
import java.util.Comparator;
import java.util.function.Function;

public class FunctionalInterfaceTypeKinds {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface NonGeneric { int apply(int x); }

    public static void main(String[] args) {
        NonGeneric ng = x -> x + 1;
        check(ng.apply(1) == 2, "non-generic functional interface type");

        Function<String, Integer> p = s -> s.length();
        check(p.apply("abcd") == 4, "parameterized functional interface type");

        @SuppressWarnings("rawtypes")
        Comparator raw = (a, b) -> 0;
        check(raw.compare("a", "b") == 0, "raw type of generic functional interface");

        Object o = (Runnable & Serializable) () -> {};
        check(o instanceof Runnable, "intersection type induces Runnable");
        check(o instanceof Serializable, "intersection type includes Serializable marker");
        ((Runnable) o).run();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
