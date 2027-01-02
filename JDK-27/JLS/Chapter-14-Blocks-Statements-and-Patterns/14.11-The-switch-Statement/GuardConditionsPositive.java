/*
 * @test
 * @summary JLS 14.11.1: a guard of type Boolean is unboxed; final, effectively
 *          final, and definitely assigned blank final variables may be used in a
 *          guard.
 * @run main GuardConditionsPositive
 */

public class GuardConditionsPositive {
    static String classify(Object o, int threshold) {   // threshold is effectively final
        final int limit = 10;
        final boolean allow;
        if (threshold >= 0) allow = true; else allow = false;
        switch (o) {
            case Integer i when i > threshold -> { return "gt"; }
            case Integer i when i < limit -> { return "lt"; }
            case String s when allow && s.length() == 2 -> { return "two"; }
            default -> { return "other"; }
        }
    }

    static String boolGuard(Object o) {
        switch (o) {
            case Integer i when Boolean.valueOf(i > 0) -> { return "pos"; }
            default -> { return "other"; }
        }
    }

    public static void main(String[] args) {
        if (!"gt".equals(classify(Integer.valueOf(5), 3))) throw new AssertionError("gt");
        if (!"lt".equals(classify(Integer.valueOf(-1), 3))) throw new AssertionError("lt");
        if (!"two".equals(classify("hi", 0))) throw new AssertionError("two");
        if (!"other".equals(classify("hi", -1))) throw new AssertionError("other");
        if (!"pos".equals(boolGuard(Integer.valueOf(1)))) throw new AssertionError("Boolean guard true");
        if (!"other".equals(boolGuard(Integer.valueOf(-1)))) throw new AssertionError("Boolean guard false");
        System.out.println("PASS");
    }
}
