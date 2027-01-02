/*
 * @test
 * @summary JLS 6.3.2.3: a while statement whose condition introduces a pattern
 *          variable when false and whose body has no reachable break targeting
 *          the while statement introduces that pattern variable into the
 *          enclosing block after the loop.
 * @run main WhileNoBreakPositive
 */

public class WhileNoBreakPositive {
    static int len(Object o) {
        while (!(o instanceof String s)) {
            // body does not break the while statement
        }
        return s.length();   // s is in scope after the while statement
    }

    public static void main(String[] args) {
        if (len("abc") != 3) throw new AssertionError("len");
        System.out.println("PASS");
    }
}
