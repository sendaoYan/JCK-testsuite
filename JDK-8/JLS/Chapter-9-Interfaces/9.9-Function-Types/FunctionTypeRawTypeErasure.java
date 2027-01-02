/*
 * @test
 * @summary JLS 9.9 (Java SE 8): the function type of the raw type of a generic
 *          functional interface is the erasure of the function type of the
 *          generic functional interface.
 * @run main FunctionTypeRawTypeErasure
 */

import java.util.Comparator;

public class FunctionTypeRawTypeErasure {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface FR<T> { void accept(T t); }
    interface GR<T extends Number> { T get(); }

    static Object seen;

    @SuppressWarnings("rawtypes")
    public static void main(String[] args) {
        Comparator raw = (a, b) -> 0;
        check(raw.compare("a", "b") == 0, "raw Comparator lambda parameters use erasure Object");

        FR fr = (Object o) -> seen = o;
        fr.accept("x");
        check("x".equals(seen), "raw FR parameter erasure is Object");

        GR gr = () -> 42;
        Number n = gr.get();
        check(n.intValue() == 42, "raw GR return type erasure is bound Number");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
