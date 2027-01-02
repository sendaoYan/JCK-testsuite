/*
 * @test
 * @summary JLS 15.12.2.2 (Java SE 8): an implicitly typed lambda expression
 *          and an inexact method reference expression are not pertinent to
 *          applicability; overload resolution therefore ignores them until
 *          the target type is known.
 * @run main PertinenceMethodReference
 */

import java.util.function.Supplier;

public class PertinenceMethodReference {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static String w(Runnable r) { return "R"; }
    static String w(Supplier<String> s) { return "S"; }

    static String w2(Runnable r) { return "R"; }
    static String w2(Supplier<Long> s) { return "S"; }

    public static void main(String[] args) {
        check("S".equals(w(() -> "x")),
                "implicitly typed lambda is not pertinent; Supplier overload selected");
        check("S".equals(w2(System::currentTimeMillis)),
                "method reference overload resolves to Supplier<Long>");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
