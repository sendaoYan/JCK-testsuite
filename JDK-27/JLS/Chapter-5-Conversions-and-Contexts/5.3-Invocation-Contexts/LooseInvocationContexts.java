/*
 * @test
 * @summary JLS 5.3: loose invocation contexts allow unboxing, boxing,
 *          unboxing followed by widening primitive conversion, and boxing
 *          followed by widening reference conversion; loose contexts are used
 *          only when no declaration is applicable in the strict phase, so
 *          f(5) chooses f(long) over f(Integer).
 * @run main LooseInvocationContexts
 */

public class LooseInvocationContexts {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static String f(long x) { return "long"; }
    static String f(Integer x) { return "Integer"; }

    static int g(Integer x) { return x; }      // boxing
    static int h(int x) { return x; }          // unboxing
    static long k(long x) { return x; }        // unboxing + widening primitive
    static Object w(Object o) { return o; }    // boxing + widening reference
    static <T extends Integer> int q(T t) { int x = t; long y = t; return x + (int) y; }

    public static void main(String[] args) {
        // Strict phase applies first: int -> long beats int -> Integer boxing.
        check(f(5).equals("long"), "strict f(long) preferred over loose f(Integer)");

        // Loose phase conversions.
        check(g(7) == 7, "boxing int -> Integer");
        check(h(Integer.valueOf(7)) == 7, "unboxing Integer -> int");
        check(k(Integer.valueOf(7)) == 7L, "unboxing + widening primitive");
        Object o = w(7);
        check(o instanceof Integer && ((Integer) o) == 7, "boxing + widening reference");
        check(q(Integer.valueOf(9)) == 18, "unboxing from type variable bounded by Integer");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
