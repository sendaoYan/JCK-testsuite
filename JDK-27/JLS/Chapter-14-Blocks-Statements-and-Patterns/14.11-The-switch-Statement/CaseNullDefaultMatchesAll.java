/*
 * @test
 * @summary JLS 14.11.3: a case null, default label applies to every value,
 *          including the null reference and non-null values.
 * @run main CaseNullDefaultMatchesAll
 */

public class CaseNullDefaultMatchesAll {
    static int pick(String s) {
        switch (s) {
            case null, default -> { return 7; }
        }
    }

    public static void main(String[] args) {
        if (pick(null) != 7) throw new AssertionError("null");
        if (pick("x") != 7) throw new AssertionError("non-null");
        int v = switch ((String) null) {
            case null, default -> 11;
        };
        if (v != 11) throw new AssertionError("switch expression null");
        System.out.println("PASS");
    }
}
