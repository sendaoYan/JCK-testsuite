/*
 * @test
 * @summary JLS 14.11.1.1: a switch block with a case null, default label is
 *          exhaustive for a String selector.
 * @run main ExhaustiveCaseNullDefault
 */

public class ExhaustiveCaseNullDefault {
    static int f(String s) {
        return switch (s) {
            case null, default -> 0;
        };
    }

    public static void main(String[] args) {
        if (f(null) != 0) throw new AssertionError("null");
        if (f("x") != 0) throw new AssertionError("x");
        System.out.println("PASS");
    }
}
