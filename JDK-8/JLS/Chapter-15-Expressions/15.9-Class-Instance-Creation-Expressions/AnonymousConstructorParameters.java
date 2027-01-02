/*
 * @test
 * @summary JLS 15.9.5.1 (Java SE 8): an anonymous constructor has one formal
 *          parameter per actual argument, matching the chosen superclass
 *          constructor; for an anonymous subclass of an inner member class
 *          its first formal parameter is the immediately enclosing instance
 *          (the explicit superclass constructor call has the form o.super(...)).
 * @run main AnonymousConstructorParameters
 */

import java.io.IOException;

public class AnonymousConstructorParameters {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class S {
        final int v;
        S(int x) { v = x; }
    }

    static class S2 {
        final int v;
        S2(int x) throws IOException {
            if (x < 0) throw new IOException("negative");
            v = x;
        }
    }

    static class Outer {
        class Inner {
            final int v;
            Inner(int x) { v = x; }
        }
    }

    void run() throws IOException {
        S s = new S(5) { };
        check(s.v == 5, "anonymous constructor forwards argument to S(int)");

        S2 s2 = new S2(7) { };
        check(s2.v == 7, "checked exception declared by enclosing method covers anonymous ctor");

        Outer o = new Outer();
        Outer.Inner in = o.new Inner(9) { };
        check(in.v == 9, "anonymous subclass of inner member class gets enclosing instance from primary");
    }

    public static void main(String[] args) throws IOException {
        new AnonymousConstructorParameters().run();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
