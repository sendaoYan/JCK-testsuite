/*
 * @test
 * @summary JLS 6.3.1.6 / 6.3.3: a pattern variable introduced by a switch label
 *          is definitely matched in the associated switch rule expression,
 *          block, or throw statement, and in all statements of an associated
 *          switch labeled statement group; a variable introduced by a guard
 *          when true is introduced by the guarded case label.
 * @run main SwitchLabelPatternScope
 */

public class SwitchLabelPatternScope {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int statementGroup(Object o) {
        return switch (o) {
            case String s:
                int n = s.length();
                yield n + s.length();   // s is in scope in subsequent statements too
            default:
                yield -1;
        };
    }

    static void ruleThrow(Object o) {
        switch (o) {
            case String s -> throw new RuntimeException(s.toString());
            default -> { }
        }
    }

    static int guard(Object o) {
        return switch (o) {
            case String s when (o instanceof CharSequence cs) -> cs.length() + s.length();
            default -> -1;
        };
    }

    public static void main(String[] args) {
        check(statementGroup("abc") == 6, "switch labeled statement group scope");
        check(guard("abcd") == 8, "guard-introduced pattern variable in rule body");
        try {
            ruleThrow("x");
            throw new AssertionError("expected RuntimeException");
        } catch (RuntimeException e) {
            check("x".equals(e.getMessage()), "switch rule throw uses pattern variable");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
