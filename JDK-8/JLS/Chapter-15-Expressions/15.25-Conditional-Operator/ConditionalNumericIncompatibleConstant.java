/*
 * @test
 * @summary JLS 15.25.2 (Java SE 8): when one operand is byte and the other is
 *          an int constant that is not representable in byte, binary numeric
 *          promotion applies and the conditional expression has type int;
 *          assigning it to byte is a compile-time error.
 * @compile/fail/ref=ConditionalNumericIncompatibleConstant.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalNumericIncompatibleConstant.java
 */

class ConditionalNumericIncompatibleConstant {
    static boolean cond(boolean v) { return v; }

    byte m() {
        return cond(true) ? (byte) 1 : 200;
    }
}
