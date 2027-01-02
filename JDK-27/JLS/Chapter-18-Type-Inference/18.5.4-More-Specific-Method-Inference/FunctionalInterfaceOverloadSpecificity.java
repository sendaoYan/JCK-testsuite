/*
 * @test
 * @summary JLS 18.5.4: testing whether a non-generic method is more specific
 *          than a generic one compares function types when both parameter types
 *          are functional interfaces; the explicitly typed lambda argument
 *          constrains the generic method's inference variable, so the
 *          non-generic overload with the matching functional interface is
 *          selected.
 * @run main FunctionalInterfaceOverloadSpecificity
 */

import java.util.function.Predicate;

public class FunctionalInterfaceOverloadSpecificity {
    static int passed = 0;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface StringPredicate { boolean test(String s); }

    static String pick(StringPredicate p) { return "StringPredicate"; }
    static <T> String pick(Predicate<T> p) { return "Predicate"; }

    public static void main(String[] args) {
        // 18.5.4 infers T = String for the generic overload; the non-generic
        // StringPredicate overload is more specific, so it is selected.
        check("StringPredicate".equals(pick((String s) -> s.isEmpty())),
              "StringPredicate overload is more specific than generic Predicate<T>");

        // An (Object) -> boolean lambda is not compatible with StringPredicate,
        // so only the generic Predicate<T> overload is applicable.
        check("Predicate".equals(pick((Object o) -> true)),
              "generic Predicate<T> overload selected when non-generic does not apply");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
