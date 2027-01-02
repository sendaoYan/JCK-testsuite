/*
 * @test
 * @summary JLS 15.22 (Java SE 8): & has higher precedence than ^, which has
 *          higher precedence than |; the operators are left-associative.
 * @run main BitwisePrecedence
 */

public class BitwisePrecedence {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // true | false ^ true & false == true | (false ^ (true & false)) == true
        check((true | false ^ true & false) == true,
              "true | false ^ true & false groups as true | (false ^ (true & false))");
        // & before ^: true ^ (true & false) == true; left-to-right would be false
        check((true ^ true & false) == true,
              "& binds tighter than ^");
        // ^ before |: true | (true ^ true) == true; left-to-right would be false
        check((true | true ^ true) == true,
              "^ binds tighter than |");
        check((false | true ^ false & true) == true,
              "combined precedence &, ^, |");

        // Same precedence relations on int operands.
        check((0x0f | 0x00 ^ 0x03 & 0x01) == (0x0f | (0x00 ^ (0x03 & 0x01))),
              "int precedence & > ^ > |");
        check((0xf0 ^ 0x0f & 0x33) == (0xf0 ^ (0x0f & 0x33)),
              "int & before ^");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
