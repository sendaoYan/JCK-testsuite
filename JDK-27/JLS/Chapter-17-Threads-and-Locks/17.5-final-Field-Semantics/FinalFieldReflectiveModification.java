/*
 * @test
 * @summary JLS 17.5.3: a final field can be modified via reflection (setAccessible
 *          plus Field.set) by implementation-dependent means; the JVM is run
 *          with --enable-final-field-mutation so the mutation is permitted and
 *          not subject to the future-blocking warning. The field is initialized
 *          in the constructor rather than by a constant expression, since changes
 *          to a constant variable are not guaranteed to be observed.
 * @run main/othervm --enable-final-field-mutation=ALL-UNNAMED FinalFieldReflectiveModification
 */

import java.lang.reflect.Field;

public class FinalFieldReflectiveModification {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Holder {
        final int value;   // instance final field, not a constant variable
        Holder(int v) { value = v; }
    }

    public static void main(String[] args) throws Exception {
        Holder h = new Holder(42);
        Field f = Holder.class.getDeclaredField("value");
        f.setAccessible(true);

        check(f.getInt(h) == 42, "initial final value");
        f.setInt(h, 7);
        check(f.getInt(h) == 7, "final field modified via reflection");
        check(new Holder(42).value == 42, "a new instance keeps its constructor value");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
