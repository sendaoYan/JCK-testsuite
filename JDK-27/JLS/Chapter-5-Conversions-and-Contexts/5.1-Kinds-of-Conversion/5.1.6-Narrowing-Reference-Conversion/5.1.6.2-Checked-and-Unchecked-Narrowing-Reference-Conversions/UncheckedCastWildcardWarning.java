/*
 * @test
 * @summary JLS 5.1.6.2: a narrowing reference conversion from List<?> to
 *          List<String> is unchecked (the target has a non-wildcard type
 *          argument), so it causes a compile-time unchecked warning.
 * @compile/fail/ref=UncheckedCastWildcardWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror UncheckedCastWildcardWarning.java
 */

import java.util.List;

class UncheckedCastWildcardWarning {
    void m(List<?> lw) {
        List<String> l = (List<String>) lw;   // unchecked warning: cast to List<String>
    }
}
