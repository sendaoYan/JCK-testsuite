/*
 * @test
 * @summary JLS 4.5.2 (Java SE 8): the type of a member m of C<T1,...,Tn> is
 *          T[A1:=T1,...,An:=Tn]; members of a wildcard parameterization use
 *          capture conversion, so List<?> get returns Object and only null
 *          may be added.
 * @run main ParameterizedMemberSubstitution
 */

import java.util.ArrayList;
import java.util.List;

class Holder<T> {
    T value;
    Holder(T v) { value = v; }
    T get() { return value; }
}

public class ParameterizedMemberSubstitution {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        Holder<String> hs = new Holder<String>("hello");
        String s = hs.get();          // T := String
        check("hello".equals(s), "Holder<String>.get() has type String");

        List<String> ls = new ArrayList<String>();
        ls.add("x");
        String first = ls.get(0);
        check("x".equals(first), "List<String>.get() has type String");

        List<?> l = ls;
        Object o = l.get(0);          // capture of ? has upper bound Object
        check("x".equals(o), "List<?>.get() has type Object");
        l.add(null);                  // null is assignable to every capture
        check(l.size() == 2, "List<?>.add(null)");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
