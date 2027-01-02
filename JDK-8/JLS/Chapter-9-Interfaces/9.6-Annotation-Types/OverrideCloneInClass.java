/*
 * @test
 * @summary JLS 9.6.4.4 (Java SE 8): a class declaration that declares clone()
 *          overrides Object.clone, so Override is legal even though
 *          Object.clone is protected.
 * @run main OverrideCloneInClass
 */

public class OverrideCloneInClass {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Beep {
        @Override protected Object clone() { return new Beep(); }
    }

    public static void main(String[] args) {
        Beep b = new Beep();
        Object c = b.clone();
        check(c instanceof Beep && c != b, "@Override protected Object clone() compiles and executes");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
