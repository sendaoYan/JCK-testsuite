/*
 * @test
 * @summary JLS 9.4.1.3: when all inherited override-equivalent methods are
 *          abstract and have the same signature, the interface inherits them
 *          without error and remains implementable.
 * @run main InterfaceInheritSameAbstractSignature
 */

interface X {
    int m(Iterable<String> a);
}

interface Y {
    int m(Iterable<String> a);
}

interface Z extends X, Y {}

public class InterfaceInheritSameAbstractSignature {
    static class Impl implements Z {
        public int m(Iterable<String> a) { return 3; }
    }

    public static void main(String[] args) {
        if (new Impl().m(java.util.List.of("a")) != 3)
            throw new AssertionError("m()");
        System.out.println("PASS");
    }
}
