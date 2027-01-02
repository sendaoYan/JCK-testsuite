/*
 * @test
 * @summary JLS 18.3.2 (Java SE 8): a bound G<alpha1,...,alphan> =
 *          capture(G<A1,...,An>) implies alpha_i = A_i when A_i is not a
 *          wildcard, and for wildcard arguments implies the corresponding
 *          bounds from the capture (e.g. for ? extends T, T <: R when
 *          alpha_i <: R; for ? super T, R <: T when R <: alpha_i). Thus
 *          inference through wildcard-typed arguments resolves to Object for
 *          List<?> and List<? super Integer>, to the upper bound for
 *          List<? extends Number>, and addAll(List<T>, List<? extends T>)
 *          accepts (List<Number>, List<Integer>).
 * @run main CaptureConversionBounds
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CaptureConversionBounds {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static <T> T first(List<T> l) {
        return l.get(0);
    }

    static <T> void addAll(List<T> dst, List<? extends T> src) {
        dst.addAll(src);
    }

    public static void main(String[] args) {
        // A_i is a wildcard: List<?> captures to fresh alpha; T is inferred as Object.
        List<?> w = Arrays.asList("a");
        Object o = first(w);
        check("a".equals(o), "first(List<?>) returns captured element as Object");

        // ? extends Number: alpha <: Number, T inferred as Number.
        List<? extends Number> wn = Arrays.asList(1.5);
        Number n = first(wn);
        check(n.doubleValue() == 1.5, "first(List<? extends Number>) returns Number");

        // ? super Integer: capture's lower bound is Integer, upper bound Object.
        List<? super Integer> ws = new ArrayList<Number>();
        ws.add(7);
        Object o2 = first(ws);
        check(Integer.valueOf(7).equals(o2), "first(List<? super Integer>) returns Object");

        // addAll(List<T>, List<? extends T>) with List<Number>, List<Integer>.
        List<Number> dst = new ArrayList<>();
        List<Integer> src = Arrays.asList(1, 2);
        addAll(dst, src);
        check(dst.size() == 2 && dst.get(0).intValue() == 1 && dst.get(1).intValue() == 2,
                "addAll infers T=Number from List<Number> and List<Integer>");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
