/*
 * @test
 * @summary JLS 16.1.10: a variable definitely assigned before a lambda
 *          expression is definitely assigned before the lambda body, so the
 *          body may read it.
 * @run main LambdaBodyAssignedDA
 */

public class LambdaBodyAssignedDA {
    static int use(int v) { return v + 1; }

    public static void main(String[] args) {
        final int k = 1;
        int[] result = new int[1];
        Runnable r = () -> {
            result[0] = use(k);
        };
        r.run();
        if (result[0] != 2) throw new AssertionError("lambda body read k: " + result[0]);
        System.out.println("PASS");
    }
}
