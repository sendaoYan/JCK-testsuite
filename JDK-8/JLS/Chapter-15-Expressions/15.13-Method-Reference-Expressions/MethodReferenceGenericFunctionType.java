/*
 * @test
 * @summary JLS 15.13.2 (Java SE 8): a method reference can be congruent with
 *          a generic function type (ListFactory <T> List<T> make() with
 *          ArrayList::new); a wildcard-parameterized functional interface
 *          type has a ground target type derived by the non-wildcard
 *          parameterization (Supplier<? extends String>).
 * @run main MethodReferenceGenericFunctionType
 */

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class MethodReferenceGenericFunctionType {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface ListFactory {
        <T> List<T> make();
    }

    public static void main(String[] args) {
        ListFactory lf = ArrayList::new;
        List<String> ls = lf.make();
        List<Number> ln = lf.make();
        ls.add("a");
        ln.add(Integer.valueOf(1));
        check(ls.size() == 1 && "a".equals(ls.get(0)), "generic function type make() -> List<String>");
        check(ln.size() == 1 && Integer.valueOf(1).equals(ln.get(0)), "generic function type make() -> List<Number>");

        Supplier<? extends String> s = String::new;
        Object o = s.get();
        check(o instanceof String && ((String) o).isEmpty(),
                "wildcard-parameterized ground target Supplier<? extends String>");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
