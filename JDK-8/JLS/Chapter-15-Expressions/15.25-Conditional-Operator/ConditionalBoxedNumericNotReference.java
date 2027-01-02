/*
 * @test
 * @summary JLS 15.25.2/15.25.3 (Java SE 8): Integer and Double operands are
 *          both numeric expressions, so the conditional is a numeric
 *          conditional expression (classified before reference conditionals)
 *          whose type is the binary numeric promotion result double, not a
 *          reference conditional lub; assigning it to Integer is a compile-time
 *          error (javac 8 reports double cannot be converted to Integer).
 * @compile/fail/ref=ConditionalBoxedNumericNotReference.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalBoxedNumericNotReference.java
 */

class ConditionalBoxedNumericNotReference {
    static boolean cond(boolean v) { return v; }

    Integer m() {
        Integer i = 1;
        Double d = 2.0;
        return cond(true) ? i : d;
    }
}
