/*
 * @test
 * @summary JLS 14.10: when assertions are disabled, an assert statement does
 *          nothing; expressions that would complete abruptly are not evaluated.
 * @run main AssertDisabledAbruptNotEvaluated
 */

public class AssertDisabledAbruptNotEvaluated {
    static int evaluations = 0;

    static boolean condBoom() {
        evaluations++;
        throw new IllegalStateException("cond-boom");
    }

    static String detailBoom() {
        evaluations++;
        throw new IllegalStateException("detail-boom");
    }

    public static void main(String[] args) {
        assert condBoom();
        assert false : detailBoom();
        if (evaluations != 0)
            throw new AssertionError("disabled assert evaluated expressions: " + evaluations);
        System.out.println("PASS");
    }
}
