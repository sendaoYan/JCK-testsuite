/*
 * @test
 * @summary JLS 3.5 (Java SE 8): the input characters - and = form the operator
 *          token -= when there is no intervening white space or comment;
 *          x -= 2 is a compound assignment.
 * @run main MinusEqualsToken
 */
public class MinusEqualsToken {
    public static void main(String[] args) {
        int x = 5;
        x -= 2;
        if (x != 3) throw new AssertionError("x -= 2 should yield 3, got " + x);
        System.out.println("PASS");
    }
}
