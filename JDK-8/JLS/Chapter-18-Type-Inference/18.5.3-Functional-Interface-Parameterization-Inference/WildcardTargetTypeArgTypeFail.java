/*
 * @test
 * @summary JLS 18.5.3 (Java SE 8): for an explicitly typed lambda targeting a
 *          wildcard-parameterized functional interface, the constraint
 *          <Pi = Qi> must be satisfiable; Predicate<Integer> has function type
 *          (Integer) -> boolean, so an explicitly typed (Number n) parameter
 *          does not match and is a compile-time error.
 * @compile/fail/ref=WildcardTargetTypeArgTypeFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardTargetTypeArgTypeFail.java
 */

import java.util.function.Predicate;

class WildcardTargetTypeArgTypeFail {
    void m() {
        Predicate<Integer> q = (Number n) -> n.equals(23);   // error: Number is not Integer
    }
}
