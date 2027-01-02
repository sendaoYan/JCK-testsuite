/*
 * @test
 * @summary JLS 8.4.3.3 (Java SE 8): inlining a final method must preserve the
 *          semantics of the method invocation: if the target of an instance
 *          method invocation is null, a NullPointerException must still be
 *          thrown, and the actual arguments are evaluated in order before the
 *          invocation.
 * @run main FinalMethodInliningPreservesSemantics
 */
final class Point {
    int x, y;
    void move(int dx, int dy) { x += dx; y += dy; }
}
public class FinalMethodInliningPreservesSemantics {
    static int sideEffect;
    static int arg(int value) { sideEffect++; return value; }
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }
    public static void main(String[] args) {
        Point p = null;
        try {
            p.move(arg(1), arg(2));
            throw new AssertionError("expected NullPointerException");
        } catch (NullPointerException expected) {
            check(sideEffect == 2, "arguments evaluated before NPE, sideEffect=" + sideEffect);
        }
        Point q = new Point();
        q.move(arg(3), arg(4));
        check(q.x == 3 && q.y == 4, "final method invocation executes");
        check(sideEffect == 4, "arguments evaluated in order for non-null target");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
