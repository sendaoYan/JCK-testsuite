/*
 * @test
 * @summary JLS 4.5.1 (Java SE 8): List<? extends String> is not assignable to
 *          List<? super String> because the type arguments are not in the
 *          containment relation.
 * @compile/fail/ref=WildcardContainmentFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardContainmentFail.java
 */

import java.util.List;

class WildcardContainmentFail {
    void m(List<? extends String> les) {
        List<? super String> e = les;
    }
}
