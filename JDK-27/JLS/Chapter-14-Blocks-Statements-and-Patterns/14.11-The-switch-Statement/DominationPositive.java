/*
 * @test
 * @summary JLS 14.11.1: a guarded label does not dominate a later unguarded
 *          label with the same pattern; a record pattern is not unconditional
 *          and therefore does not dominate a following default label.
 * @run main DominationPositive
 */

public class DominationPositive {
    record R(int v) { }
    record S(int v) { }

    static int guardedThenUnguarded(Integer j) {
        switch (j) {
            case Integer i when i <= 0 -> { return 0; }
            case Integer i -> { return i; }
        }
    }

    static int recordWithDefault(Object o) {
        switch (o) {
            case R(int v) -> { return v; }
            case S(int v) -> { return -v; }
            default -> { return 100; }
        }
    }

    public static void main(String[] args) {
        if (guardedThenUnguarded(Integer.valueOf(-3)) != 0) throw new AssertionError("guard applies");
        if (guardedThenUnguarded(Integer.valueOf(7)) != 7) throw new AssertionError("unguarded applies");
        if (recordWithDefault(new R(4)) != 4) throw new AssertionError("R");
        if (recordWithDefault(new S(4)) != -4) throw new AssertionError("S");
        if (recordWithDefault("other") != 100) throw new AssertionError("default");
        System.out.println("PASS");
    }
}
