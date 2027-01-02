/*
 * @test
 * @summary JLS 15.12.2.5 (Java SE 8): for an explicitly typed lambda
 *          expression, a functional interface type S is more specific than T
 *          when R2 is void, R1 <: R2, R1 is primitive and R2 is reference
 *          with primitive result expressions, or R1 is reference and R2 is
 *          primitive with reference result expressions; among
 *          override-equivalent maximally specific methods the single
 *          concrete method is chosen, or for abstract methods the most
 *          specific return type is chosen.
 * @run main FunctionalInterfaceMoreSpecificLambda
 */

public class FunctionalInterfaceMoreSpecificLambda {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface A { int f(); }
    interface B { Integer f(); }
    static String w(A a) { return "A"; }
    static String w(B b) { return "B"; }

    interface V { void f(); }
    interface R { int f(); }
    static String g(V v) { return "V"; }
    static String g(R r) { return "R"; }

    interface C { String f(); }
    interface D { Object f(); }
    static String h(C c) { return "C"; }
    static String h(D d) { return "D"; }

    // A default method overriding an abstract method: override-equivalent
    // maximally specific methods, the concrete one is chosen.
    interface I2 { String m(); }
    interface I1 extends I2 {
        default String m() { return "Default"; }
    }
    static class ImplDefault implements I1 { }

    // Two abstract override-equivalent methods with covariant returns: same
    // erasure, the most specific return type (String) is chosen.
    interface X { Object m(); }
    interface Y { String m(); }
    interface Z extends X, Y { }
    static class ImplCovariant implements Z {
        public String m() { return "S"; }
    }

    public static void main(String[] args) {
        check("A".equals(w(() -> 1)),
                "primitive-returning A is more specific than reference-returning B");
        check("B".equals(w(() -> Integer.valueOf(1))),
                "reference-returning B is more specific than primitive A for a reference result expression");
        check("R".equals(g(() -> 1)),
                "value-returning R is more specific than void V because R2 is void");
        check("C".equals(h(() -> "x")),
                "C (String) is more specific than D (Object) because String <: Object");

        check("Default".equals(new ImplDefault().m()),
                "the concrete default method is selected among override-equivalent maximally specific methods");

        Z z = new ImplCovariant();
        String s = z.m();   // compile-time type is the most specific return type String
        check("S".equals(s), "most specific return type chosen among abstract override-equivalent methods");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
