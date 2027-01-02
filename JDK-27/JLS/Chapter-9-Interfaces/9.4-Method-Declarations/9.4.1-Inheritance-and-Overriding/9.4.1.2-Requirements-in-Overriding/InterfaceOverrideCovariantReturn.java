/*
 * @test
 * @summary JLS 9.4.1.2: the relationship between the return type of an
 *          interface method and the return types of overridden interface
 *          methods follows JLS 8.4.8.3, so a covariant return type is legal.
 * @run main InterfaceOverrideCovariantReturn
 */

interface A {
    default Object m() { return "a"; }
}

interface B extends A {
    @Override
    default String m() { return "b"; }
}

public class InterfaceOverrideCovariantReturn {
    static class Impl implements B {}

    public static void main(String[] args) {
        A a = new Impl();
        if (!"b".equals(a.m()))
            throw new AssertionError("m(): " + a.m());
        System.out.println("PASS");
    }
}
