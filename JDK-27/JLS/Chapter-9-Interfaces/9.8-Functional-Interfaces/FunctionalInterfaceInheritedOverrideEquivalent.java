/*
 * @test
 * @summary JLS 9.8 (Example 9.8-2): override-equivalent inherited abstract
 *          methods logically represent a single method, and generic methods
 *          with logically the same signature also define a functional
 *          interface.
 * @run main FunctionalInterfaceInheritedOverrideEquivalent
 */

import java.lang.FunctionalInterface;

import java.util.function.Function;

public class FunctionalInterfaceInheritedOverrideEquivalent {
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

    interface X3 {
        <T> T execute(Function<T, T> a);
    }

    interface Y3 {
        <S> S execute(Function<S, S> a);
    }

    @FunctionalInterface
    interface Exec extends X3, Y3 {}

    public static void main(String[] args) {
        Z z = a -> 1;
        if (z.m(java.util.List.of("a")) != 1)
            throw new AssertionError("Z.m");
        Z2 z2 = a -> a;
        if (!java.util.List.of("a").equals(z2.m(java.util.List.of("a"))))
            throw new AssertionError("Z2.m");
        System.out.println("PASS");
    }
}
