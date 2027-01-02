/*
 * @test
 * @summary JLS 4.12.4 (Java SE 8): a local variable declared without an
 *          initializer is effectively final when every assignment to it
 *          occurs while it is definitely unassigned; assigning it in both
 *          branches of an if/else leaves it effectively final and capturable
 *          by a lambda.
 * @run main EffectivelyFinalUninitializedLocal
 */

public class EffectivelyFinalUninitializedLocal {
    interface IntSupplier { int get(); }

    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        boolean c = true;
        int x;
        if (c) x = 1; else x = 2;
        IntSupplier s = () -> x;
        check(s.get() == 1, "lambda captures if/else-assigned local");

        c = false;
        int y;
        if (c) y = 1; else y = 2;
        IntSupplier t = () -> y;
        check(t.get() == 2, "else branch value");

        int z;
        z = 3;
        IntSupplier u = () -> z;
        check(u.get() == 3, "single assignment without initializer");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
