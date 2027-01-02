/*
 * @test
 * @summary JLS 15.16 (Java SE 8): a cast to an intersection type may tag a
 *          lambda expression; the resulting object implements every
 *          interface type in the intersection.
 * @run main IntersectionCastLambda
 */

public class IntersectionCastLambda {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        java.io.Serializable s = (java.lang.Runnable & java.io.Serializable) () -> { };
        check(s instanceof java.lang.Runnable, "lambda result is a Runnable");
        check(s instanceof java.io.Serializable, "lambda result is Serializable");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
