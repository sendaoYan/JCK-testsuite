/*
 * @test
 * @summary JLS 4.10.4 (Java SE 8): lub(Integer, String) is an intersection
 *          type that is a subtype of both Serializable and Comparable<?>;
 *          lub(ArrayList<Integer>, ArrayList<Double>) is List<? extends
 *          Number>; the compiler must implement lub as specified.
 * @run main LeastUpperBoundIntersection
 */

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class LeastUpperBoundIntersection {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        boolean c = true;
        Serializable s = c ? "a" : 1;
        Comparable<?> cmp = c ? "a" : 1;
        Object o = c ? "a" : 1;
        check("a".equals(s), "lub(String, Integer) <: Serializable");
        check("a".equals(cmp), "lub(String, Integer) <: Comparable<?>");
        check("a".equals(o), "lub(String, Integer) <: Object");

        List<? extends Number> ln = c ? new ArrayList<Integer>() : new ArrayList<Double>();
        check(ln.isEmpty(), "lub of two ArrayList parameterizations");
        List<?> l = c ? new ArrayList<String>() : new ArrayList<Integer>();
        check(l.isEmpty(), "lub(ArrayList<String>, ArrayList<Integer>) is List<?>");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
