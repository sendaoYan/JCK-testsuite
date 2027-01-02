/*
 * @test
 * @summary JLS 18.5.1 / 15.12.2.2-3 (Java SE 8): applicability is first tested
 *          in the strict invocation phase and only then in the loose invocation
 *          phase. A primitive int argument is applicable in the strict phase to
 *          f(int) but not to a generic f(T) (which would require boxing), so
 *          f(int) is chosen; an Integer argument selects f(T); a String
 *          argument selects f(T). A generic method with two parameters cannot
 *          be applied to one argument.
 * @run main StrictThenLooseInvocation
 */

public class StrictThenLooseInvocation {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static String f(int x) { return "int"; }
    static <T> String f(T x) { return "T"; }

    static <T> String g(T a, T b) { return "T,T"; }

    public static void main(String[] args) {
        check("int".equals(f(1)), "strict phase selects f(int) for primitive int");
        check("T".equals(f("s")), "f(T) selected for String");
        check("T".equals(f(Integer.valueOf(1))), "f(T) selected for boxed Integer in strict phase");
        check("T".equals(f(1L)), "f(T) selected for long (f(int) not applicable in strict phase)");
        check("T,T".equals(g(1, 1)), "generic two-arg method infers T=Integer");
        check("T,T".equals(g(1, 1.0)), "generic two-arg method infers T via loose invocation");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
