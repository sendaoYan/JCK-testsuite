/*
 * @test
 * @summary JLS 8.8.7.1 (Example 8.8.7.1-2): a qualified superclass constructor
 *          invocation provides the immediately enclosing instance for an inner
 *          superclass; two instances may share the same enclosing instance.
 * @run main QualifiedSuperclassConstructorInvocation
 */

class Outer {
    int secret = 5;
    class Inner {
        int getSecret() { return secret; }
        void setSecret(int s) { secret = s; }
    }
}

class ChildOfInner extends Outer.Inner {
    ChildOfInner(Outer x) { x.super(); }
}

public class QualifiedSuperclassConstructorInvocation {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        Outer x = new Outer();
        ChildOfInner a = new ChildOfInner(x);
        ChildOfInner b = new ChildOfInner(x);
        check(a != b, "distinct ChildOfInner instances");
        check(b.getSecret() == 5, "initial shared secret");
        a.setSecret(6);
        check(b.getSecret() == 6, "both instances share the same enclosing Outer instance");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
