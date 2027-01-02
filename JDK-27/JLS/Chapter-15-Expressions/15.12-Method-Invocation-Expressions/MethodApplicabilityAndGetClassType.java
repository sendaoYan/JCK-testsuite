/*
 * @test
 * @summary JLS 15.12.2.1/15.12.2.6: a method applicable by strict invocation
 *          is not found, so the search continues with loose invocation,
 *          where unboxing conversion lets g(int) be called with an Integer;
 *          and for the getClass method of Object the invocation type's return
 *          type is Class<? extends |T|> where T is the type searched.
 * @run main MethodApplicabilityAndGetClassType
 */

public class MethodApplicabilityAndGetClassType {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static int g(int x) { return x; }
    static long h(long x) { return x; }

    public static void main(String[] args) {
        check(g(Integer.valueOf(1)) == 1, "phase 2 unboxing applies to g(int)");
        check(h(Integer.valueOf(2)) == 2L, "phase 2 unboxing applies to h(long)");

        Class<? extends String> c = "".getClass();
        check(c == String.class, "getClass on String has type Class<? extends String>");

        Class<? extends MethodApplicabilityAndGetClassType> self =
                new MethodApplicabilityAndGetClassType().getClass();
        check(self == MethodApplicabilityAndGetClassType.class,
                "getClass on T has type Class<? extends T>");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
