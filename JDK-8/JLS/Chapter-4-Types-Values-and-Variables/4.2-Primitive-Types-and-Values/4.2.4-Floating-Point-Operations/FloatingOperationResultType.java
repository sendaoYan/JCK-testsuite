/*
 * @test
 * @summary JLS 4.2.4 (Java SE 8): if at least one operand of a binary
 *          operator is floating-point the operation is a floating-point
 *          operation; if any operand is double the result is double,
 *          otherwise it is float.
 * @run main FloatingOperationResultType
 */

public class FloatingOperationResultType {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        check(((Object) (1 + 2.0f)) instanceof Float, "int + float has type float");
        check(((Object) (1L + 2.0f)) instanceof Float, "long + float has type float");
        check(((Object) (1.0f + 1.0)) instanceof Double, "float + double has type double");
        check(((Object) (1.0f * 2)) instanceof Float, "float * int has type float");
        check(((Object) (1.0f / 2.0)) instanceof Double, "float / double has type double");
        check(((Object) (1 + 2)) instanceof Integer, "int + int remains int");
        check(1 + 2.0f == 3.0f, "value of int + float");
        check(1.0f + 1.0 == 2.0, "value of float + double");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
