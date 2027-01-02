/*
 * @test
 * @summary JLS 18.3 / 18.3.1 (Java SE 8): complementary bounds S <: alpha and
 *          alpha <: T are incorporated as <S <: T>; when that constraint holds
 *          the invocation is applicable, e.g. f(1) for <T extends Number> T f(T)
 *          and g(1) for <T extends Number & Comparable<T>> T g(T).
 * @run main ComplementaryBoundsPass
 */

public class ComplementaryBoundsPass {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static <T extends Number> T f(T x) { return x; }

    static <T extends Number & Comparable<T>> T g(T x) { return x; }

    public static void main(String[] args) {
        Integer a = f(1);
        check(a == 1, "T=Integer satisfies T <: Number");
        Integer b = g(2);
        check(b == 2, "T=Integer satisfies Number & Comparable<T>");
        Double d = f(1.5);
        check(d == 1.5, "T=Double satisfies T <: Number");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
