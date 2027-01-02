/*
 * @test
 * @summary JLS 14.11.3: if evaluation of the selector expression completes
 *          abruptly, the entire switch statement completes abruptly for the
 *          same reason.
 * @run main SwitchSelectorAbruptPropagates
 */

public class SwitchSelectorAbruptPropagates {
    static Object boom() {
        throw new IllegalStateException("selector");
    }

    public static void main(String[] args) {
        try {
            switch (boom()) {
                case String s -> { }
                default -> { }
            }
            throw new AssertionError("switch should complete abruptly");
        } catch (IllegalStateException e) {
            if (!"selector".equals(e.getMessage()))
                throw new AssertionError("message: " + e.getMessage());
        }
        System.out.println("PASS");
    }
}
