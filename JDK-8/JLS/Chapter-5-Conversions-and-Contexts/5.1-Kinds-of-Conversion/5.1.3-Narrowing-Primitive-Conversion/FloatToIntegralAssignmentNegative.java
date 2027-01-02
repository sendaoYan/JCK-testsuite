/*
 * @test
 * @summary JLS 5.1.3/5.2 (Java SE 8): a narrowing primitive conversion from
 *          float/double to an integral type is not permitted in an assignment
 *          context (no implicit narrowing for floating-point constants).
 * @compile/fail/ref=FloatToIntegralAssignmentNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FloatToIntegralAssignmentNegative.java
 */

class FloatToIntegralAssignmentNegative {
    void m() {
        long l = 3.5f;   // error: possible lossy conversion from float to long
        int i = 1.5;     // error: possible lossy conversion from double to int
    }
}
