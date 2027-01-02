/*
 * @test
 * @summary JLS 15.25.3 (Java SE 8): the type of a standalone reference
 *          conditional expression is lub(Integer, String), not either operand
 *          type; the lub does not declare Integer.intValue(), so selecting a
 *          method that exists only on one operand is a compile-time error.
 * @compile/fail/ref=ConditionalStandaloneLubNotOperandType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalStandaloneLubNotOperandType.java
 */

class ConditionalStandaloneLubNotOperandType {
    static boolean cond(boolean v) { return v; }

    int m() {
        return (cond(true) ? "s" : Integer.valueOf(1)).intValue();
    }
}
