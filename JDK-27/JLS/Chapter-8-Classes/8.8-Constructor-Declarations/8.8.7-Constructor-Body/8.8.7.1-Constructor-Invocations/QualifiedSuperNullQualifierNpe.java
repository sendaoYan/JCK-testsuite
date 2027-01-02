/*
 * @test
 * @summary JLS 8.8.7.1: in a qualified superclass constructor invocation, if the
 *          Primary expression evaluates to null, a NullPointerException is raised
 *          and the invocation completes abruptly.
 * @run main QualifiedSuperNullQualifierNpe
 */

class NpeOuter {
    int secret = 7;
    class Inner {
        int getSecret() { return secret; }
    }
}

class NpeChild extends NpeOuter.Inner {
    NpeChild(NpeOuter x) { x.super(); }
}

public class QualifiedSuperNullQualifierNpe {
    public static void main(String[] args) {
        NpeOuter x = new NpeOuter();
        if (new NpeChild(x).getSecret() != 7) throw new AssertionError("qualified super");
        try {
            new NpeChild(null);
            throw new AssertionError("expected NullPointerException");
        } catch (NullPointerException expected) {
            // null qualifying expression raises NPE
        }
        System.out.println("PASS");
    }
}
