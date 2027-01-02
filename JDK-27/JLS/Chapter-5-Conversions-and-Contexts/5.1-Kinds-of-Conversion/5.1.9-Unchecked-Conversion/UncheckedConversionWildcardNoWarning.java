/*
 * @test
 * @summary JLS 5.1.9 (Java SE 27): use of an unchecked conversion causes no
 *          compile-time unchecked warning when all type arguments are
 *          unbounded wildcards.
 * @compile -Xlint:unchecked -Werror UncheckedConversionWildcardNoWarning.java
 */

import java.util.List;

class UncheckedConversionWildcardNoWarning {
    void m(List raw, List[] rawArr) {
        List<?> lw = raw;             // no warning: unbounded wildcard
        List<?>[] lwArr = rawArr;     // no warning: unbounded wildcard
    }
}
