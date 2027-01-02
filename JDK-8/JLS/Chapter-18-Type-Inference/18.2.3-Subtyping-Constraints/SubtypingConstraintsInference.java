/*
 * @test
 * @summary JLS 18.2.3 (Java SE 8): a subtyping constraint <S <: T> reduces by
 *          the form of T: for an array type T'[], <S' <: T'> (or equality of
 *          primitive component types); for a type variable T with a lower
 *          bound B, <S <: B>; for an intersection type I1 & ... & In, one
 *          constraint per component; and for type arguments, <S <= T> handles
 *          wildcard-to-wildcard containment (? super T' vs ? super S' yields
 *          <T' <: S'>, etc.).
 * @run main SubtypingConstraintsInference
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SubtypingConstraintsInference {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    @SafeVarargs
    static <T> T[] arrays(T... a) {
        return a;
    }

    static <T extends Number & Comparable<T>> T bounded(T x) {
        return x;
    }

    static <T> void contain(List<? super T> d, List<? extends T> s) {
        d.addAll(s);
    }

    public static void main(String[] args) {
        // T is an array type T'[]: component subtyping is used.
        Object[] r1 = arrays(new String[] {"a"}, new Integer[] {1});
        check(r1.length == 2, "two array arguments collected");
        check(r1[0] instanceof String[] && "a".equals(((String[]) r1[0])[0]),
                "first element is String[]");
        check(r1[1] instanceof Integer[] && ((Integer[]) r1[1])[0] == 1,
                "second element is Integer[]");

        String[] r2 = arrays(new String[] {"x"});
        check(r2.length == 1 && "x".equals(r2[0]), "T=String for a single String[] vararg");

        // T is a type variable with lower bound? bounded's T is an inference
        // variable constrained by an intersection: Number & Comparable<T>.
        Integer i = bounded(1);
        check(i == 1, "Integer satisfies Number & Comparable<T> intersection bound");

        // <S <= T> wildcard-to-wildcard: List<? super Integer> and
        // List<? extends Integer> infer T=Integer.
        List<? super Integer> d = new ArrayList<Number>();
        List<? extends Integer> s = Arrays.asList(1, 2);
        contain(d, s);
        List<?> view = d;
        check(view.size() == 2
                && Integer.valueOf(1).equals(view.get(0))
                && Integer.valueOf(2).equals(view.get(1)),
                "wildcard-to-wildcard constraints infer T=Integer");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
