/*
 * @test
 * @summary JLS 18.5.4 (Java SE 8): when the second of two applicable methods is
 *          generic and its formal parameter type Ti is a parameterization of a
 *          functional interface, an explicitly typed lambda argument generates
 *          constraints <Uj = Vj> between the function types and a return type
 *          constraint <R1 <: R2>; if those bounds resolve without false then
 *          the first method is more specific than the second.
 * @run main FunctionalInterfaceMoreSpecificTest
 */

public class FunctionalInterfaceMoreSpecificTest {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    // Overloads such as h(List<String>) and <T> h(List<T>) cannot be declared
    // together (same erasure), so unrelated functional interfaces are used to
    // reach the functional-interface parameter branch of 18.5.4.
    interface F1 { String get(String s); }
    interface F2<T> { T get(T s); }

    static String k(F1 f) { return "F1:" + f.get("hi"); }
    static <T> String k(F2<T> f) { return "F2:" + f.get(null); }

    public static void main(String[] args) {
        // Both k(F1) and <T> k(F2<T>) are applicable to (String s) -> s.
        // 18.5.4 infers F2<String> from <String = T> and checks String <: T,
        // so k(F1) is more specific and is chosen.
        check("F1:hi".equals(k((String s) -> s)),
                "F1 chosen for explicitly typed (String s) -> s");

        // For (Object s) -> "x", F1 is not applicable (Object not assignable
        // to String), so the generic F2<T> with T=Object is chosen.
        check("F2:x".equals(k((Object s) -> "x")),
                "F2 chosen when F1 is not applicable");

        // The lambda body is executed with the inferred parameter type.
        final String[] seen = new String[1];
        String r = k((String s) -> { seen[0] = s; return s; });
        check("F1:hi".equals(r) && "hi".equals(seen[0]), "F1 lambda body runs with String parameter");
        seen[0] = null;
        r = k((Object s) -> { seen[0] = String.valueOf(s); return "x"; });
        check("F2:x".equals(r) && "null".equals(seen[0]), "F2 lambda body runs with Object parameter");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
