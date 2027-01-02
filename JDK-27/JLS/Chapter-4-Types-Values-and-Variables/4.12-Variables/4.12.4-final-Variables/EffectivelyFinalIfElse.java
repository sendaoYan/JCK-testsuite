/*
 * @test
 * @summary JLS 4.12.4: a local variable declared without an initializer is
 *          effectively final when every assignment to it occurs while it is
 *          definitely unassigned; assigning it in both branches of an if/else
 *          leaves it effectively final and capturable by a lambda.
 * @run main EffectivelyFinalIfElse
 */

public class EffectivelyFinalIfElse {
    interface IntSupplier { int get(); }

    public static void main(String[] args) {
        boolean c = true;
        int x;
        if (c) x = 1; else x = 2;
        IntSupplier s = () -> x;
        if (s.get() != 1) throw new AssertionError("lambda captures if/else-assigned local");

        c = false;
        int y;
        if (c) y = 1; else y = 2;
        IntSupplier t = () -> y;
        if (t.get() != 2) throw new AssertionError("else branch value");
        System.out.println("PASS");
    }
}
