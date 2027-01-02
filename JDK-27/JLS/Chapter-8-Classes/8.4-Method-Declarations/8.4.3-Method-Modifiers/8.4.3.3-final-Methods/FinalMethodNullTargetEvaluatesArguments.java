/*
 * @test
 * @summary JLS 8.4.3.3: inlining a final method must preserve invocation
 *          semantics: if the target is null a NullPointerException is thrown,
 *          and the actual arguments are evaluated before the invocation.
 * @run main FinalMethodNullTargetEvaluatesArguments
 */

final class FinalMovePoint {
    int x, y;
    void move(int dx, int dy) { x += dx; y += dy; }
}

public class FinalMethodNullTargetEvaluatesArguments {
    static int evaluated;

    static int sideEffect() {
        evaluated++;
        return 1;
    }

    public static void main(String[] args) {
        FinalMovePoint p = new FinalMovePoint();
        p.move(sideEffect(), 2);
        if (p.x != 1 || p.y != 2) throw new AssertionError("normal invocation");
        if (evaluated != 1) throw new AssertionError("argument evaluated once");
        evaluated = 0;
        FinalMovePoint nullTarget = null;
        try {
            nullTarget.move(sideEffect(), 1);
            throw new AssertionError("expected NullPointerException");
        } catch (NullPointerException expected) {
            // inlining must still throw NPE for a null target
        }
        if (evaluated != 1) throw new AssertionError("argument must be evaluated before NPE");
        System.out.println("PASS");
    }
}
