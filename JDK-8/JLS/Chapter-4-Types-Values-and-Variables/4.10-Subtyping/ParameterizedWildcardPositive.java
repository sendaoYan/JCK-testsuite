/*
 * @test
 * @summary JLS 4.10 (Java SE 8): while C<T> is not a subtype of C<S>, it is a
 *          subtype of C<? extends S> when T <: S (via wildcard containment).
 * @run main ParameterizedWildcardPositive
 */

import java.util.ArrayList;
import java.util.List;

public class ParameterizedWildcardPositive {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        List<String> ls = new ArrayList<String>();
        ls.add("x");
        List<? extends Object> leo = ls;
        check(leo.size() == 1 && "x".equals(leo.get(0)), "List<String> <: List<? extends Object>");
        List<? extends Object> leo2 = new ArrayList<String>();
        check(leo2.isEmpty(), "fresh wildcard list");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
