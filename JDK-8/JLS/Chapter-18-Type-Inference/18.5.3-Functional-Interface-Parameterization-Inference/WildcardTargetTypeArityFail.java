/*
 * @test
 * @summary JLS 18.5.3 (Java SE 8): if the number of explicit lambda parameters
 *          n differs from the number of parameter types k of the function type,
 *          no valid parameterization of the wildcard-parameterized functional
 *          interface exists and a compile-time error occurs.
 * @compile/fail/ref=WildcardTargetTypeArityFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardTargetTypeArityFail.java
 */

import java.util.function.Predicate;

class WildcardTargetTypeArityFail {
    void m() {
        Predicate<? super Integer> r = (Number n, Number m) -> true;   // error: arity mismatch
    }
}
