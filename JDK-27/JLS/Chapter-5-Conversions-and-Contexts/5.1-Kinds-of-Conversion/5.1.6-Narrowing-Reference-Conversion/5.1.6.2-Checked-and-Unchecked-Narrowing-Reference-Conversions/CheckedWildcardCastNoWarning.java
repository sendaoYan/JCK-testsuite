/*
 * @test
 * @summary JLS 5.1.6.2 (Java SE 27): a narrowing reference conversion is checked
 *          (not unchecked) when all type arguments of the target are unbounded
 *          wildcards, so no compile-time unchecked warning is given.
 * @compile -Xlint:unchecked -Werror CheckedWildcardCastNoWarning.java
 */

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

class CheckedWildcardCastNoWarning {
    static Collection<?> upcast(ArrayList raw) {
        return (Collection<?>) raw;   // all type arguments are unbounded wildcards
    }

    static List<?> toWildcard(List raw) {
        return (List<?>) raw;         // all type arguments are unbounded wildcards
    }
}
