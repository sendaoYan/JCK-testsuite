/*
 * @test
 * @summary JLS 18.5.3 (Java SE 8): when an explicitly typed lambda expression
 *          targets a wildcard-parameterized functional interface type, the
 *          ground target type is derived by inferring the type arguments from
 *          the lambda's parameter types.
 * @run main WildcardTargetTypeLambda
 */

import java.util.function.Consumer;
import java.util.function.Predicate;

public class WildcardTargetTypeLambda {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // JLS 18.5.3 example: Predicate<? super Integer> is parameterized as
        // Predicate<Number> because the lambda is explicitly typed (Number n).
        Predicate<? super Integer> p = (Number n) -> n.equals(23);
        check(p.test(23), "Predicate<? super Integer> inferred as Predicate<Number>");
        check(!p.test(24), "inferred Predicate<Number> evaluates the lambda body");

        // A second wildcard-parameterized target: Consumer<? super Number> is
        // parameterized as Consumer<Object> to match the explicit parameter type.
        final Object[] seen = new Object[1];
        Consumer<? super Number> c = (Object o) -> seen[0] = o;
        c.accept(5);
        check(Integer.valueOf(5).equals(seen[0]), "Consumer<? super Number> inferred as Consumer<Object>");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
