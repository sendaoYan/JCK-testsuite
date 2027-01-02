/*
 * @test
 * @summary JLS 15.9 (Java SE 8): a class instance creation expression that
 *          uses the diamond form is a poly expression if it appears in an
 *          assignment context or an invocation context; the type arguments of
 *          the class are inferred from the target type.
 * @run main DiamondPolyTarget
 */

import java.util.ArrayList;
import java.util.List;

public class DiamondPolyTarget {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static <T> List<T> passThrough(List<T> x) { return x; }

    static List<String> make() { return new ArrayList<>(); }

    public static void main(String[] args) {
        List<String> l = new ArrayList<>();       // assignment context
        l.add("a");
        String s = l.get(0);                      // inferred as ArrayList<String>
        check("a".equals(s), "diamond inferred String in assignment context");

        List<String> l2 = passThrough(new ArrayList<>());   // invocation context
        l2.add("b");
        String s2 = l2.get(0);
        check("b".equals(s2), "diamond inferred String in invocation context");

        List<Integer> l3 = passThrough(new ArrayList<>());
        l3.add(42);
        Integer i = l3.get(0);
        check(i == 42, "diamond inferred Integer in invocation context");

        List<String> l4 = make();
        check(l4.isEmpty(), "diamond in return expression context");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
