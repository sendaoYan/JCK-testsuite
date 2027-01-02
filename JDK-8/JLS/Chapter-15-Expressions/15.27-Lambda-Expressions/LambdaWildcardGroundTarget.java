/*
 * @test
 * @summary JLS 15.27.3 / 18.5.3 / 9.9 (Java SE 8): when the target type is a
 *          wildcard-parameterized functional interface, an explicitly typed
 *          lambda infers its ground target type from the parameter types
 *          (18.5.3), while an implicitly typed lambda uses the non-wildcard
 *          parameterization (9.9): ? super Integer gives Integer, ? super
 *          String gives String.
 * @run main LambdaWildcardGroundTarget
 */

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class LambdaWildcardGroundTarget {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // Explicitly typed lambda: (Number n) infers Predicate<Number>, which
        // is a subtype of Predicate<? super Integer>.
        Predicate<? super Integer> explicitNumber = (Number n) -> n.equals(23);
        check(explicitNumber.test(23), "explicit (Number n) tests 23");
        check(!explicitNumber.test(24), "explicit (Number n) rejects 24");

        // Implicitly typed lambda: non-wildcard parameterization of
        // Predicate<? super Integer> is Predicate<Integer>, so n is Integer
        // and Integer.compareTo is available.
        Predicate<? super Integer> implicitInteger = n -> n.compareTo(0) > 0;
        check(implicitInteger.test(5), "implicit n is Integer (compareTo)");
        check(!implicitInteger.test(-5), "implicit n compares negative");

        // Implicitly typed lambda: Consumer<? super String> is
        // Consumer<String>, so s.trim() is available.
        StringBuilder sb = new StringBuilder();
        Consumer<? super String> implicitString = s -> sb.append(s.trim());
        implicitString.accept("  hi  ");
        check(sb.toString().equals("hi"), "implicit s is String (trim)");

        // Explicitly typed lambda: (Object o) infers Consumer<Object>, also a
        // subtype of Consumer<? super String>.
        StringBuilder sb2 = new StringBuilder();
        Consumer<? super String> explicitObject = (Object o) -> sb2.append("obj:").append(o);
        explicitObject.accept("a");
        check(sb2.toString().equals("obj:a"), "explicit (Object o) infers Consumer<Object>");

        // Explicitly typed lambda with a parameter that is not a supertype of
        // the wildcard's lower bound fails (see LambdaWildcardExplicitIncompatible).
        Function<? super Integer, String> explicitSuper = (Number n) -> n.toString();
        check(explicitSuper.apply(7).equals("7"), "explicit (Number n) infers Function<Number,String>");

        // JLS example shape: Function<? super String, ? extends Integer>.
        // Implicit lambda: ground target is Function<String, Integer>, so
        // s.length() compiles and runs.
        Function<? super String, ? extends Integer> fnImplicit = s -> s.length();
        check(fnImplicit.apply("abcd") == 4, "implicit s is String in Function<? super String,? extends Integer>");
        // Explicit lambda: (Object o) infers Function<Object, ? extends Integer>,
        // which is a subtype of the target type.
        Function<? super String, ? extends Integer> fnExplicit = (Object o) -> o.toString().length();
        check(fnExplicit.apply("xyz") == 3, "explicit (Object o) infers Function<Object,? extends Integer>");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
