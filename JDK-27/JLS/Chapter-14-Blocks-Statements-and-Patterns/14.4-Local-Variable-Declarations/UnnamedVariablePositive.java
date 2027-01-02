/*
 * @test
 * @summary JLS 14.4: an unnamed local variable may have an initializer, and
 *          multiple unnamed local variables may be declared in the same block.
 * @run main UnnamedVariablePositive
 */

public class UnnamedVariablePositive {
    public static void main(String[] args) {
        int _ = 5;
        int _ = 6;
        int sum = 0;
        for (int _ : new int[]{1, 2, 3}) sum += 1;
        if (sum != 3) throw new AssertionError("sum == " + sum);
        System.out.println("PASS");
    }
}
