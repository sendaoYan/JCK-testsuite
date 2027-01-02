/*
 * @test
 * @summary JLS 4.2.4 (Java SE 8): floating-point arithmetic rounds the exact
 *          result to the nearest representable value; if two representable
 *          values are equally near, the one with its least significant bit
 *          zero (even) is chosen.
 * @run main RoundToNearestEven
 */

public class RoundToNearestEven {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        // At 2^53 the spacing of doubles is 2: 2^53 + 1 rounds back to 2^53
        // (even), and 2^53 + 3 is halfway between 2^53 + 2 and 2^53 + 4 and
        // rounds to 2^53 + 4 (even significand).
        double h = 9007199254740992.0;   // 2^53
        check(h + 1 == h, "2^53 + 1 rounds to 2^53");
        check(h + 3 == h + 4, "2^53 + 3 ties to even 2^53 + 4");
        check(h + 2 != h, "2^53 + 2 is representable");

        // Half an ulp above 1.0 is a tie; 1.0 has an even significand.
        double ulp = Math.ulp(1.0);
        check(1.0 + ulp / 2 == 1.0, "tie at 1.0 + ulp/2 rounds to even 1.0");
        // 1.5 ulp above 1.0 is a tie between 1+ulp (odd) and 1+2ulp (even).
        check(1.0 + ulp * 1.5 == 1.0 + ulp * 2.0, "1.5 ulp tie rounds to even");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
