/*
 * @test
 * @summary JLS 4.11: List<?> is a legal field type and formal parameter type;
 *          the restriction on wildcards applies only to the listed type
 *          contexts.
 * @run main WildcardInFieldAndParameter
 */

import java.util.ArrayList;
import java.util.List;

public class WildcardInFieldAndParameter {
    List<?> field = new ArrayList<String>();

    static int size(List<?> p) { return p.size(); }

    public static void main(String[] args) {
        WildcardInFieldAndParameter o = new WildcardInFieldAndParameter();
        if (o.field.size() != 0) throw new AssertionError("wildcard field");
        List<String> l = new ArrayList<String>();
        l.add("a");
        if (size(l) != 1) throw new AssertionError("wildcard parameter");
        System.out.println("PASS");
    }
}
