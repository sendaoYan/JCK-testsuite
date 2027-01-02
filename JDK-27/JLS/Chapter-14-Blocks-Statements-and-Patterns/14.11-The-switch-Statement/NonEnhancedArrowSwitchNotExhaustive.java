/*
 * @test
 * @summary JLS 14.11.2: a switch statement that is not an enhanced switch
 *          statement is not required to be exhaustive, even when it uses switch
 *          rules.
 * @run main NonEnhancedArrowSwitchNotExhaustive
 */

public class NonEnhancedArrowSwitchNotExhaustive {
    public static void main(String[] args) {
        int r = 0;
        switch (2) {
            case 1 -> r = 1;
        }
        if (r != 0) throw new AssertionError("r == " + r);
        System.out.println("PASS");
    }
}
