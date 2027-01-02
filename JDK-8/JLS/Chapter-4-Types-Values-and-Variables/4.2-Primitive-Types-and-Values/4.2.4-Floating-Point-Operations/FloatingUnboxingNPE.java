/*
 * @test
 * @summary JLS 4.2.4 (Java SE 8): any floating-point operator can throw a
 *          NullPointerException if unboxing conversion of a null reference
 *          is required.
 * @run main FloatingUnboxingNPE
 */

public class FloatingUnboxingNPE {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        Double d = null;
        try {
            double r = d + 1.0;
            throw new AssertionError("expected NullPointerException, got " + r);
        } catch (NullPointerException expected) {
            passed++;
        }
        Float f = null;
        try {
            float r = f * 2.0f;
            throw new AssertionError("expected NullPointerException, got " + r);
        } catch (NullPointerException expected) {
            passed++;
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
