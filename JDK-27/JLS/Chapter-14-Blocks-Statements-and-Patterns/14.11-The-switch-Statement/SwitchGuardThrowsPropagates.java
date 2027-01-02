/*
 * @test
 * @summary JLS 14.11.3 / 14.11.1.2: if evaluation of a guard completes abruptly
 *          while determining which switch label applies, the entire switch
 *          statement completes abruptly for the same reason.
 * @run main SwitchGuardThrowsPropagates
 */

public class SwitchGuardThrowsPropagates {
    static boolean boom() {
        throw new IllegalStateException("guard");
    }

    public static void main(String[] args) {
        Object o = "x";
        try {
            switch (o) {
                case String s when boom() -> { }
                default -> { }
            }
            throw new AssertionError("switch should complete abruptly");
        } catch (IllegalStateException e) {
            if (!"guard".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
        }
        System.out.println("PASS");
    }
}
