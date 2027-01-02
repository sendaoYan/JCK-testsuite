/*
 * @test
 * @summary JLS 4.9 (Java SE 8): an intersection type T1 & ... & Tn may be
 *          produced by a cast expression combining interfaces; its values
 *          are values of all constituent types.
 * @run main IntersectionTypeCastToInterfaces
 */

import java.io.Serializable;

public class IntersectionTypeCastToInterfaces {
    static int passed;
    static void check(boolean c, String what) {
        if (c) { passed++; } else { throw new AssertionError("check failed: " + what); }
    }

    public static void main(String[] args) {
        Object o = "abc";
        Serializable s = (Serializable & Comparable<?>) o;
        check(s.equals("abc"), "intersection cast value");
        check(s instanceof Comparable, "value is a Comparable");

        Runnable r = (Serializable & Runnable) () -> {};
        Serializable sr = (Serializable) r;
        check(sr == r, "intersection cast of lambda to Serializable preserves identity");
        check(r instanceof Runnable && r instanceof Serializable,
                "lambda intersection value belongs to both interfaces");
        r.run();
        System.out.println("PASS (" + passed + " assertions)");
    }
}
