/*
 * @test
 * @summary JLS 3.8: yield is excluded from UnqualifiedMethodIdentifier, so an
 *          invocation of a method named yield must be qualified; this.yield()
 *          and t.yield() are valid method invocations.
 * @run main YieldMethodQualified
 */
public class YieldMethodQualified {
    int yield() { return 1; }
    int yield(int x) { return x; }

    void m() {
        int y = this.yield();
        if (y != 1) throw new AssertionError("this.yield() returned " + y);
        if (this.yield(5) != 5) throw new AssertionError("this.yield(5)");
    }

    public static void main(String[] args) {
        YieldMethodQualified t = new YieldMethodQualified();
        if (t.yield() != 1) throw new AssertionError("t.yield()");
        t.m();
        System.out.println("PASS");
    }
}
