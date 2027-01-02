/*
 * @test
 * @summary JLS 18.2.4: equality constraints on type arguments reduce wildcard
 *          equality (? = ? and ? extends S' = ? extends T'); the diamond
 *          operator with a wildcard target gives the inference variable only
 *          an Object upper bound, and a lower-bounded wildcard functional
 *          interface target is inferred through its function type.
 * @run main WildcardEqualityConstraints
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class WildcardEqualityConstraints {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static <T> void sameExtends(List<? extends T> x, List<? extends T> y) { }

    public static void main(String[] args) {
        List<?> l = new ArrayList<>();   // alpha <: Object only
        check(l.isEmpty(), "diamond infers for List<?> target");
        Comparator<? super String> c = (String a, String b) -> a.compareTo(b);
        check(c.compare("a", "b") < 0, "Comparator<? super String> target");
        List<? extends Number> n1 = Arrays.asList(1, 2);
        List<? extends Integer> n2 = Arrays.asList(3);
        sameExtends(n1, n2);
        check(n1.get(0).intValue() == 1 && n2.get(0) == 3,
              "wildcard bounds infer T=Number");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
