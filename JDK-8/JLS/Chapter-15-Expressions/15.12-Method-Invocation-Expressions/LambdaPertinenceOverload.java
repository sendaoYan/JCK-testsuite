/*
 * @test
 * @summary JLS 15.12.2.2 (Java SE 8): an explicitly typed lambda expression
 *          is not pertinent to applicability to a generic method m when the
 *          corresponding target type (derived from m's signature) is a type
 *          parameter of m; an implicitly typed lambda expression is never
 *          pertinent.  The overloads below therefore are not ambiguous.
 * @run main LambdaPertinenceOverload
 */

import java.util.function.Function;

public class LambdaPertinenceOverload {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static <T> String m(T t) { return "T"; }
    static <T> String m(Function<T, T> f) { return "F"; }

    static String n(Object o) { return "O"; }
    static String n(Function<Integer, Integer> f) { return "Fun"; }

    public static void main(String[] args) {
        check("F".equals(m((Integer x) -> x)),
                "explicitly typed lambda: overload targeting type parameter T is not pertinent");
        check("F".equals(m((String s) -> s)),
                "explicitly typed lambda with String still resolves to the functional interface overload");
        check("Fun".equals(n(x -> x)),
                "implicitly typed lambda is not pertinent; Function is more specific than Object");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
