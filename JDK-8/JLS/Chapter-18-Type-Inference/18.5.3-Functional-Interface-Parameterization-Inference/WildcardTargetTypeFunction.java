/*
 * @test
 * @summary JLS 18.5.3 (Java SE 8): when an explicitly typed lambda targets a
 *          wildcard-parameterized functional interface type F<A1,...,Am>, the
 *          ground target type is derived by solving <Pi = Qi> for fresh
 *          inference variables; Function<? extends Number, String> with
 *          (Integer i) is parameterized as Function<Integer, String> and
 *          Comparator<? super Integer> with (Object, Object) as
 *          Comparator<Object>.
 * @run main WildcardTargetTypeFunction
 */

import java.util.Comparator;
import java.util.function.Function;

public class WildcardTargetTypeFunction {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        Function<? extends Number, String> f = (Integer i) -> "x" + i;
        // The capture of ? extends Number cannot accept an int directly, but
        // null is assignable; the lambda body concatenates its Integer arg.
        String r = f.apply(null);
        check("xnull".equals(r), "Function<? extends Number,String> parameterized with Integer: " + r);

        Comparator<? super Integer> c = (Object a, Object b) ->
                ((Integer) a).compareTo((Integer) b);
        check(c.compare(1, 2) < 0, "Comparator<? super Integer> parameterized with Object");
        check(c.compare(2, 1) > 0, "Comparator<? super Integer> parameterized with Object (reverse)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
