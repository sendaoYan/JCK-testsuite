/*
 * @test
 * @summary JLS 14.14.1.1: when ForInit is a list of statement expressions, the
 *          expressions are evaluated left to right and their values are
 *          discarded; ForUpdate is evaluated left to right in each iteration.
 * @run main ForInitLeftToRight
 */

public class ForInitLeftToRight {
    static StringBuilder log = new StringBuilder();
    static int log(int v) { log.append(v); return v; }

    public static void main(String[] args) {
        int i;
        for (log(1), log(2), log(3), i = 0; i < 2; log(9), i++) {
            log.append('b');
        }
        if (!"123b9b9".equals(log.toString()))
            throw new AssertionError("log == " + log);
        System.out.println("PASS");
    }
}
