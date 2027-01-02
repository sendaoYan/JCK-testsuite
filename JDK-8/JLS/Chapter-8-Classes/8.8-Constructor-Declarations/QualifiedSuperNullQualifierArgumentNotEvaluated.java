/*
 * @test
 * @summary JLS 8.8.7.1 (Java SE 8): in a qualified superclass constructor
 *          invocation, if the qualifying expression p evaluates to null, a
 *          NullPointerException is raised before the constructor arguments are
 *          evaluated.
 * @run main QualifiedSuperNullQualifierArgumentNotEvaluated
 */

class NullqOuter {
    int secret = 7;
    class Inner {
        int seen;
        Inner(int v) { seen = v; }
    }
}

class NullqChild extends NullqOuter.Inner {
    static boolean evaluated;
    static int arg() {
        evaluated = true;
        return 42;
    }
    NullqChild(NullqOuter x) { x.super(arg()); }
}

public class QualifiedSuperNullQualifierArgumentNotEvaluated {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        NullqOuter x = new NullqOuter();
        NullqChild good = new NullqChild(x);
        check(good.seen == 42, "argument evaluated when qualifier is non-null");
        check(NullqChild.evaluated, "argument side effect occurred for non-null qualifier");

        NullqChild.evaluated = false;
        try {
            new NullqChild(null);
            throw new AssertionError("expected NullPointerException for null qualifier");
        } catch (NullPointerException expected) {
            check(!NullqChild.evaluated, "constructor argument not evaluated when qualifier is null");
        }
        System.out.println("PASS (" + passed + " assertions)");
    }
}
