/*
 * @test
 * @summary JLS 4.2.4: when at least one operand is float and none is double,
 *          the operation is carried out in 32-bit floating-point arithmetic;
 *          with a double operand it is carried out in 64-bit arithmetic.
 * @run main Float32BitArithmetic
 */

public class Float32BitArithmetic {
    static float addF(float a, float b) { return a + b; }
    static double addD(double a, double b) { return a + b; }

    public static void main(String[] args) {
        float f = 1e8f + 1f;
        if (f != 1e8f) throw new AssertionError("float addition must round to 32 bits: " + f);
        if (addF(1e8f, 1f) != 1e8f) throw new AssertionError("32-bit float arithmetic");

        double d = (double) 1e8f + 1.0;
        if (d == (double) 1e8f) throw new AssertionError("double addition must keep the 1");
        if (addD((double) 1e8f, 1.0) == addD((double) 1e8f, 0.0)) {
            throw new AssertionError("64-bit double arithmetic");
        }

        Object result = 1.0f + 1f;
        if (!(result instanceof Float)) throw new AssertionError("float-only result is float");

        System.out.println("PASS");
    }
}
