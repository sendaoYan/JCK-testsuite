/*
 * @test
 * @summary JLS 9.8: the definition of functional interface excludes methods
 *          that are also public methods of Object, so an interface declaring
 *          equals(Object) plus one other abstract method is functional.
 * @run main FunctionalInterfaceObjectMethodsExcluded
 */

import java.lang.FunctionalInterface;

public class FunctionalInterfaceObjectMethodsExcluded {
    @FunctionalInterface
    interface ComparatorLike {
        boolean equals(Object obj);
        int compare(Object o1, Object o2);
    }

    interface NonFunc {
        boolean equals(Object obj);
    }

    @FunctionalInterface
    interface Func extends NonFunc {
        int compare(String o1, String o2);
    }

    public static void main(String[] args) {
        ComparatorLike c = (a, b) -> a.hashCode() - b.hashCode();
        if (c.compare("a", "a") != 0) throw new AssertionError("compare");
        Func f = (a, b) -> a.length() - b.length();
        if (f.compare("a", "bbb") != -2) throw new AssertionError("compare lengths");
        System.out.println("PASS");
    }
}
