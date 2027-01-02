/*
 * @test
 * @summary JLS 18.5.1 / 18.5.2.1: applicability inference for Arrays.asList(1,
 *          2.0) resolves alpha to the intersection Number & Comparable<...>;
 *          invocation type inference then equates alpha with the target type
 *          List<Number> or List<Serializable>.
 * @run main ApplicabilityInferenceAsList
 */

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

public class ApplicabilityInferenceAsList {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        List<Number> ln = Arrays.asList(1, 2.0);
        check(ln.size() == 2 && ln.get(0).equals(1) && ln.get(1).equals(2.0),
              "List<Number> target infers T=Number");
        List<Serializable> ls = Arrays.asList(1, 2.0);
        check(ls.size() == 2 && ls.get(0).equals(1) && ls.get(1).equals(2.0),
              "List<Serializable> target infers T=Serializable");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
