/*
 * @test
 * @summary JLS 15.12.4.1 (Java SE 8): when the invocation mode is static the
 *          Primary expression is evaluated and its result discarded, so a
 *          null Primary does not throw; for an instance method the Primary
 *          is fully evaluated before any argument expression, and if it
 *          completes abruptly no argument is evaluated (Examples 15.12.4.1-1
 *          and 15.12.4.1-2).
 * @run main StaticMethodTargetEvaluation
 */

public class StaticMethodTargetEvaluation {
    static int passed;
    static final StringBuilder log = new StringBuilder();

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static String mountain = "Monadnock";

    static StaticMethodTargetEvaluation favorite() {
        log.append("Mount ");
        return null;
    }

    static void mountain() {
        log.append("Monadnock");
    }

    static StaticMethodTargetEvaluation target() {
        log.append("T");
        return new StaticMethodTargetEvaluation();
    }

    static int arg(String tag, int v) {
        log.append(tag);
        return v;
    }

    int combine(int a, int b) {
        log.append(":").append(a + b);
        return a + b;
    }

    static StaticMethodTargetEvaluation boom() {
        log.append("B");
        throw new IllegalStateException("boom");
    }

    public static void main(String[] args) {
        // Example 15.12.4.1-1: static invocation mode, null Primary is discarded
        log.setLength(0);
        favorite().mountain();
        check("Mount Monadnock".equals(log.toString()),
                "Primary evaluated then discarded, null does not throw: " + log);

        StaticMethodTargetEvaluation ref = null;
        log.setLength(0);
        ref.mountain();
        check("Monadnock".equals(log.toString()),
                "ExpressionName with static mode is evaluated and discarded: " + log);

        // Example 15.12.4.1-2: Primary evaluated before any argument expression
        String s = "one";
        boolean starts = s.startsWith(s = "two");
        check(!starts, "s.startsWith(s = \"two\") is false");
        check("two".equals(s), "s is assigned to \"two\" while target was \"one\"");

        log.setLength(0);
        int r = target().combine(arg("A", 1), arg("B", 2));
        check(r == 3, "combine returns 3");
        check("TAB:3".equals(log.toString()), "Primary evaluated before arguments: " + log);

        log.setLength(0);
        try {
            boom().combine(arg("X", 1), arg("Y", 2));
            check(false, "invocation unexpectedly completed");
        } catch (IllegalStateException e) {
            check("boom".equals(e.getMessage()), "Primary exception is propagated");
        }
        check("B".equals(log.toString()), "no argument evaluated when Primary completes abruptly: " + log);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
