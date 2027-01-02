/*
 * @test
 * @summary JLS 18.5.3: where a lambda with explicit parameter types targets a
 *          functional interface type with a wildcard type argument, functional
 *          interface parameterization inference derives the ground target type
 *          by equating the lambda parameter types with the function type's
 *          parameter types. Reproduces the JLS example
 *          Predicate<? super Integer> p = (Number n) -> ..., whose ground
 *          target type is Predicate<Number>, a subtype of Predicate<? super
 *          Integer> but not of Predicate<Integer>.
 * @run main WildcardParameterizationInference
 */

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class WildcardParameterizationInference {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // JLS 18.5.3 example: the lambda is a Predicate<Number>, which is a
        // subtype of Predicate<? super Integer> but not Predicate<Integer>.
        Predicate<? super Integer> is23 = (Number n) -> n.equals(23);
        check(is23.test(23), "Predicate<Number> accepted for Predicate<? super Integer>");
        check(!is23.test(24), "Predicate<Number> false case");

        // Lower-bounded wildcard: Consumer<? super Integer> infers
        // Consumer<Number> for an explicitly typed (Number) lambda.
        final int[] captured = new int[1];
        Consumer<? super Integer> sink = (Number n) -> captured[0] = n.intValue();
        sink.accept(7);
        check(captured[0] == 7, "Consumer<Number> accepted for Consumer<? super Integer>");

        // Lower bound Object: Predicate<? super Number> infers
        // Predicate<Object> for an explicitly typed (Object) lambda.
        Predicate<? super Number> nonNull = (Object o) -> o != null;
        check(nonNull.test(3), "Predicate<Object> accepts an Integer");
        check(!nonNull.test(null), "Predicate<Object> accepts null");

        // Upper-bounded result wildcard: Function<? super String, ? extends
        // CharSequence> infers Function<Object, CharSequence>.
        Function<? super String, ? extends CharSequence> f = (Object o) -> (String) o + "!";
        check("hi!".contentEquals(f.apply("hi")),
              "Function<Object, CharSequence> accepted for wildcard target");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
