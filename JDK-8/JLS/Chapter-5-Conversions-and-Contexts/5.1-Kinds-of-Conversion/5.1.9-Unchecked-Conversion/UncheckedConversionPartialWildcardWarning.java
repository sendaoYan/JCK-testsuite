/*
 * @test
 * @summary JLS 5.1.9 (Java SE 8): an unchecked conversion to a parameterized
 *          type produces an unchecked warning unless ALL type arguments are
 *          unbounded wildcards; Map<String, ?> has one bounded type argument
 *          and therefore still warns.
 * @compile/fail/ref=UncheckedConversionPartialWildcardWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror UncheckedConversionPartialWildcardWarning.java
 */

import java.util.Map;

class UncheckedConversionPartialWildcardWarning {
    void m(Map rawMap) {
        Map<String, ?> partial = rawMap;   // not all type arguments are unbounded wildcards
    }
}
