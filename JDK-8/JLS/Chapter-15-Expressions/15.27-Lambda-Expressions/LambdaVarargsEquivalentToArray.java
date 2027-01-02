/*
 * @test
 * @summary JLS 15.27.1 (Java SE 8): "No distinction is made between the
 *          following lambda parameter lists: (int... x) -> .. and
 *          (int[] x) -> .." - either form can implement a functional
 *          interface whose method is fixed arity or variable arity; a final
 *          declared-type parameter is allowed when it is not assigned.
 * @run main LambdaVarargsEquivalentToArray
 */

@FunctionalInterface
interface VarargsSink {
    void m(int... xs);
}

@FunctionalInterface
interface ArraySink {
    void m(int[] xs);
}

public class LambdaVarargsEquivalentToArray {
    static int passed;
    static final StringBuilder log = new StringBuilder();

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        VarargsSink v1 = (int[] xs) -> log.append(xs.length);
        VarargsSink v2 = (int... xs) -> log.append(xs.length);
        ArraySink a1 = (int[] xs) -> log.append(xs.length);
        ArraySink a2 = (int... xs) -> log.append(xs.length);

        v1.m(1, 2, 3);
        check("3".equals(log.toString()), "int[] lambda with a variable arity interface method");
        log.setLength(0);

        v2.m(4, 5);
        check("2".equals(log.toString()), "int... lambda with a variable arity interface method");
        log.setLength(0);

        a1.m(new int[]{1});
        check("1".equals(log.toString()), "int[] lambda with an array interface method");
        log.setLength(0);

        a2.m(new int[]{2, 3});
        check("2".equals(log.toString()), "int... lambda with an array interface method");

        java.util.function.UnaryOperator<Integer> inc = (final Integer x) -> x + 1;
        check(inc.apply(4) == 5, "final declared-type parameter is allowed when not assigned");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
