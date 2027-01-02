/*
 * @test
 * @summary JLS 9.8 (Examples 9.8-1 and 9.8-2): public methods of Object are
 *          excluded from the functional interface definition, and inherited
 *          abstract methods with override-equivalent signatures logically
 *          represent a single method.
 * @run main FunctionalInterfaceObjectAndInheritedMethods
 */

import java.util.Arrays;

public class FunctionalInterfaceObjectAndInheritedMethods {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface ComparatorLike {
        boolean equals(Object obj);
        int compare(Object o1, Object o2);
    }

    interface NonFunc {
        boolean equals(Object obj);
    }

    interface Func extends NonFunc {
        int compare(String o1, String o2);
    }

    interface X {
        int m(Iterable<String> arg);
    }

    interface Y {
        int m(Iterable<String> arg);
    }

    interface Z extends X, Y {}

    interface X2 {
        Iterable m(Iterable<String> arg);
    }

    interface Y2 {
        Iterable<String> m(Iterable arg);
    }

    interface Z2 extends X2, Y2 {}

    public static void main(String[] args) {
        ComparatorLike c = (a, b) -> a.hashCode() - b.hashCode();
        check(c.compare("a", "a") == 0, "equals(Object) excluded; compare(Object,Object) is the single abstract method");

        Func f = (a, b) -> a.length() - b.length();
        check(f.compare("a", "bbb") == -2, "subinterface of equals-only interface is functional");

        Z z = a -> 1;
        check(z.m(Arrays.asList("a")) == 1, "identical inherited signatures count as one method");

        Z2 z2 = a -> a;
        check(Arrays.asList("a").equals(z2.m(Arrays.asList("a"))),
              "subsignature and return-type-substitutable inherited methods count as one");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
