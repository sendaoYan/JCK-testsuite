/*
 * @test
 * @summary JLS 18.5.3: functional interface parameterization inference yields no
 *          valid parameterization when the lambda's explicit parameter types
 *          produce a functional interface type that is not a subtype of the
 *          wildcard-parameterized target type, or when the lambda's arity does
 *          not match the function type's parameter count.
 * @compile/fail/ref=WildcardParameterizationInvalid.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardParameterizationInvalid.java
 */

import java.util.function.Predicate;

class WildcardParameterizationInvalid {
    // Inferred Predicate<String> is not a subtype of Predicate<? super Integer>.
    Predicate<? super Integer> wrongType = (String s) -> true;
    // Arity mismatch: no valid parameterization exists.
    Predicate<? super Integer> wrongArity = (Number n, Number m) -> true;
}
