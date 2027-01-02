/*
 * @test
 * @summary JLS 15.13.2: unlike a lambda expression, a method reference can be
 *          congruent with a generic function type (a function type with type
 *          parameters). ArrayList::new is compatible with ListFactory whose
 *          make() is generic, and the type argument is inferred at each
 *          invocation.
 * @run main GenericFunctionTypeMethodReference
 */

import java.util.ArrayList;
import java.util.List;

public class GenericFunctionTypeMethodReference {
    interface ListFactory {
        <T> List<T> make();
    }

    public static void main(String[] args) {
        ListFactory lf = ArrayList::new;
        List<String> ls = lf.make();
        List<Number> ln = lf.make();
        if (!(ls instanceof ArrayList) || !(ln instanceof ArrayList))
            throw new AssertionError("expected ArrayList instances");
        ls.add("x");
        if (!"x".equals(ls.get(0)))
            throw new AssertionError("List<String> usable");
        ln.add(Integer.valueOf(1));
        if (ln.get(0).intValue() != 1)
            throw new AssertionError("List<Number> usable");
        System.out.println("PASS");
    }
}
