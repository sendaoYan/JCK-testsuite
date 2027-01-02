/*
 * @test
 * @summary JLS 16.6 (Java SE 8): V is definitely assigned before an anonymous
 *          class declaration iff it is definitely assigned after the class
 *          instance creation expression that declares the anonymous class; a
 *          variable assigned before the creation expression is therefore
 *          definitely assigned inside the anonymous class body.
 * @run main AnonymousClassAssignedDA
 */

public class AnonymousClassAssignedDA {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        int[] seen = { 0 };
        int x;
        x = 1;
        Runnable r = new Runnable() {
            public void run() { seen[0] = x; }
        };
        r.run();
        check(seen[0] == 1, "anonymous class body sees variable assigned before creation expression");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
