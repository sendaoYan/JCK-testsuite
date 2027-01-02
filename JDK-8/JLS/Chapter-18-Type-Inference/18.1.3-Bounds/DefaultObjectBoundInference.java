/*
 * @test
 * @summary JLS 18.1.3 (Java SE 8): for each type parameter without a TypeBound
 *          the initial bound set contains alpha <: Object. For
 *          Collections.<T>emptyList() with no lower bounds and target type
 *          Object, T resolves to Object; with target List<Object>, T is
 *          instantiated to Object.
 * @run main DefaultObjectBoundInference
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DefaultObjectBoundInference {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    public static void main(String[] args) {
        Object o = Collections.emptyList();
        check(o instanceof List, "emptyList() inferred with T=Object is a List");
        check(((List<?>) o).isEmpty(), "inferred emptyList is empty");

        List<Object> lo = new ArrayList<>(Collections.emptyList());
        lo.add("x");
        check(lo.size() == 1 && "x".equals(lo.get(0)),
                "diamond infers Object from List<Object> target");

        List<Object> lo2 = Collections.emptyList();
        check(lo2.isEmpty(), "target List<Object> instantiates T=Object");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
