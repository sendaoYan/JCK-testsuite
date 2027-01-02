/*
 * @test
 * @summary JLS 18.5.2.1: when the return type of a generic method is a
 *          parameterized type with a wildcard type argument, fresh inference
 *          variables are introduced and the return type is related to the
 *          target type through capture conversion, so the type argument is
 *          inferred from the target type.
 * @run main WildcardReturnCaptureInference
 */

import java.util.Collections;
import java.util.List;

public class WildcardReturnCaptureInference {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static <T> List<? extends T> wrap(T t) { return Collections.singletonList(t); }

    public static void main(String[] args) {
        List<? extends Number> ln = wrap(3);
        check(ln.size() == 1 && ln.get(0).intValue() == 3,
              "T inferred as Integer for List<? extends Number>");
        List<? extends CharSequence> lc = wrap("x");
        check(lc.size() == 1 && "x".contentEquals(lc.get(0)),
              "T inferred as String for List<? extends CharSequence>");
        List<?> lo = wrap(new Object());
        check(lo.size() == 1, "List<?> target accepts wildcard return");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
