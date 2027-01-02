/*
 * @test
 * @summary JLS 18.3.1: complementary bounds alpha = S and T <: alpha imply the
 *          new constraint T <: S; when T is a subtype of S the invocation is
 *          well-typed and succeeds.
 * @run main ComplementaryBoundsInference
 */

import java.util.ArrayList;
import java.util.List;

public class ComplementaryBoundsInference {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static <T> void m(T a, List<T> l) { l.add(a); }
    static <T> void m3(T a, T b, List<T> l) { l.add(a); l.add(b); }

    public static void main(String[] args) {
        List<Number> ln = new ArrayList<>();
        m(1, ln);                    // alpha = Number, Integer <: alpha
        check(ln.size() == 1 && ln.get(0).equals(1), "m infers T=Number");
        List<Number> ln2 = new ArrayList<>();
        m3(1, 2, ln2);               // alpha = Number, Integer <: alpha
        check(ln2.size() == 2, "m3 infers T=Number");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
