/*
 * @test
 * @summary JLS 4.10.4 (Java SE 8): the least upper bound (lub) of two reference
 *          types is the most specific common supertype. It drives conditional
 *          expression typing and type inference for the conditional operator.
 * @run main LeastUpperBound
 */

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class LeastUpperBound {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // lub(String, Integer) is an intersection type including Serializable;
        // assigning to Serializable requires that lub precision at compile time.
        Serializable s = true ? "a" : 1;
        check("a".equals(s), "conditional lub result is a String");

        // lub of two sibling types yields their common superclass Number.
        Number n = true ? Integer.valueOf(1) : Double.valueOf(2.0);
        check(n.doubleValue() == 1.0, "lub(Integer, Double) is Number");

        // lub(ArrayList<String>, ArrayList<Integer>) is usable as List<?>.
        List<?> l = true ? new ArrayList<String>() : new ArrayList<Integer>();
        check(l.isEmpty(), "lub of two parameterizations is a wildcard List");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
