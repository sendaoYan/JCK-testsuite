/*
 * @test
 * @summary JLS 15.12.4.1/15.12.4.2 (Examples 15.12.4.1-2 and 15.7.4-2): the
 *          target reference of an instance method invocation is fully
 *          evaluated before any argument expression; argument expressions are
 *          evaluated left to right and if one completes abruptly later
 *          arguments are not evaluated; for a variable arity invocation with
 *          a k != n argument list a new array is created, while an array
 *          argument compatible with T[] is passed through unchanged.
 * @run main MethodInvocationEvaluationOrder
 */

public class MethodInvocationEvaluationOrder {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int id;
    static int oops() {
        throw new IllegalStateException("oops");
    }
    static void test(int a, int b, int c) { }

    static int[] passThrough(int... xs) { return xs; }
    static int[] fresh(int... xs) { return xs; }

    public static void main(String[] args) {
        // target reference evaluated before argument expressions
        String s = "one";
        check(!s.startsWith(s = "two"), "startsWith target is the old \"one\"");

        // abrupt argument stops evaluation of later arguments
        id = 0;
        try {
            test(id = 1, oops(), id = 3);
            throw new AssertionError("expected IllegalStateException");
        } catch (IllegalStateException e) {
            check(id == 1, "third argument not evaluated after second threw");
        }

        // varargs: array argument passed through without copying
        int[] a = { 1 };
        int[] r1 = passThrough(a);
        check(r1 == a, "passThrough(a) returns the same array");

        // varargs: individual arguments create a fresh array per invocation
        int[] r2 = fresh(1, 2);
        int[] r3 = fresh(1, 2);
        check(r2 != r3 && r2.length == 2 && r2[0] == 1 && r2[1] == 2,
                "fresh(1, 2) creates a new array each call");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
