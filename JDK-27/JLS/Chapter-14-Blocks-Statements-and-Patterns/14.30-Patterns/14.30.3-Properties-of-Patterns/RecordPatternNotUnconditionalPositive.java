/*
 * @test
 * @summary JLS 14.30.3: no record pattern is unconditional because the null
 *          reference does not match a record pattern, so a following default
 *          label is not dominated.
 * @run main RecordPatternNotUnconditionalPositive
 */

public class RecordPatternNotUnconditionalPositive {
    record R(int x) { }

    static int f(R r) {
        switch (r) {
            case R(int v) -> { return v; }
            default -> { return -1; }
        }
    }

    static int g(Object o) {
        switch (o) {
            case Integer _ -> { return 1; }
            case R(int v) -> { return 2; }
            default -> { return 0; }
        }
    }

    public static void main(String[] args) {
        if (f(new R(7)) != 7) throw new AssertionError("f(R)");
        if (g(Integer.valueOf(5)) != 1) throw new AssertionError("g(Integer)");
        if (g(new R(0)) != 2) throw new AssertionError("g(R)");
        if (g("s") != 0) throw new AssertionError("g(String)");
        System.out.println("PASS");
    }
}
