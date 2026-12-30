/*
 * @test
 * @summary JLS 15.19: shift operators; >> is sign-preserving, >>> is
 *          zero-filling, and the shift distance is masked to the low 5 bits
 *          for int.
 * @run main ShiftOperators
 */

public class ShiftOperators {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int fi(int x) { return x; }

    public static void main(String[] args) {
        check(fi(8) << fi(1) == 16, "<<");
        check(fi(8) >> fi(1) == 4, ">>");
        check(fi(-8) >> fi(1) == -4, ">> sign-preserving");
        check(fi(-8) >>> fi(1) == 0x7FFFFFFC, ">>> zero-filling");
        check(fi(1) << fi(32) == 1, "shift distance masked (32)");
        check(fi(1) << fi(33) == 2, "shift distance masked (33)");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
