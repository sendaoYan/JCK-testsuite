/*
 * @test
 * @summary JLS 15.11.1 (Java SE 8): for a non-static field access, if the
 *          Primary evaluates to null a NullPointerException is thrown; the
 *          type of the Primary, not the run-time class of the object,
 *          determines which field is accessed (Example 15.11.1-1).
 * @run main FieldAccessPrimaryNull
 */

public class FieldAccessPrimaryNull {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class S { int x = 0; }
    static class T extends S { int x = 1; }
    static class Box { int v = 5; }

    public static void main(String[] args) {
        S s = null;
        boolean caught = false;
        try {
            int y = s.x;
            check(y == 0, "null Primary unexpectedly produced a value");
        } catch (NullPointerException e) {
            caught = true;
        }
        check(caught, "null Primary on a non-static field access throws NullPointerException");

        S st = new T();
        check(st.x == 0, "s.x uses the declared type S even when s holds a T");

        Box b = new Box();
        check(b.v == 5, "field read through a Primary");
        b.v = 8;
        check(b.v == 8, "field write through a Primary");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
