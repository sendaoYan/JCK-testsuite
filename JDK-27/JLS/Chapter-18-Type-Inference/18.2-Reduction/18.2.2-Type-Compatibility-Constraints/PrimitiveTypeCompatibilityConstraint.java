/*
 * @test
 * @summary JLS 18.2.2: in a type compatibility constraint, a primitive S is
 *          boxed before reduction and a primitive T is boxed and turned into an
 *          equality constraint, so inference can box primitive arguments and
 *          unbox the inferred result for a primitive target.
 * @run main PrimitiveTypeCompatibilityConstraint
 */

public class PrimitiveTypeCompatibilityConstraint {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static <T> T pick(T a, T b) { return a; }

    public static void main(String[] args) {
        int r = pick(1, 2);        // target int boxes to Integer: alpha = Integer
        check(r == 1, "primitive target int infers T=Integer and unboxes");
        long l = pick(3L, 4L);
        check(l == 3L, "primitive target long infers T=Long and unboxes");
        double d = pick(1.5, 2.5);
        check(d == 1.5, "primitive target double infers T=Double and unboxes");
        Number n = pick(5, 6);     // primitive arguments box to Integer
        check(n.intValue() == 5, "primitive arguments box to Integer");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
