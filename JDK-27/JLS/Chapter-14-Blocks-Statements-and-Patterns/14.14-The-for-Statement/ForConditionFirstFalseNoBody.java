/*
 * @test
 * @summary JLS 14.14.1.2: if the Expression of a basic for statement is false
 *          the first time it is evaluated, the Statement is not executed.
 * @run main ForConditionFirstFalseNoBody
 */

public class ForConditionFirstFalseNoBody {
    public static void main(String[] args) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 0; i++) sb.append(i);
        if (sb.length() != 0) throw new AssertionError("body executed: " + sb);
        System.out.println("PASS");
    }
}
