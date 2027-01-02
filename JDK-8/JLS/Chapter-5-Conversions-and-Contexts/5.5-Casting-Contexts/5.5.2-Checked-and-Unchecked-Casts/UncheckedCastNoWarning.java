/*
 * @test
 * @summary JLS 5.5.2 (Java SE 8): a cast that is statically known to be
 *          correct (S <: T), a cast to a parameterized type whose type
 *          arguments are all unbounded wildcards, and a cast suppressed by
 *          the SuppressWarnings("unchecked") annotation do not cause warnings.
 * @compile -Xlint:unchecked -Werror UncheckedCastNoWarning.java
 */

import java.util.ArrayList;
import java.util.List;

class UncheckedCastNoWarning {
    @SuppressWarnings("unchecked")
    void suppressed(Object o) {
        List<String> ls = (List<String>) o;
    }

    void allWildcards(Object o) {
        List<?> lq = (List<?>) o;
    }

    void staticallyCorrect() {
        List<String> ls = (List<String>) new ArrayList<String>();
    }
}
