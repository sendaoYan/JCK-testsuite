/*
 * @test
 * @summary JLS 5.1.9 (Java SE 8): use of an unchecked conversion does not
 *          cause a compile-time unchecked warning if all type arguments Ti of
 *          the target parameterized type are unbounded wildcards.
 * @compile -Xlint:unchecked -Werror UncheckedConversionAllWildcards.java
 */

import java.util.List;
import java.util.Map;

class UncheckedConversionAllWildcards {
    void m(List rawList, Map rawMap) {
        List<?> lq = rawList;      // all type arguments are unbounded wildcards
        Map<?, ?> mq = rawMap;     // all type arguments are unbounded wildcards
    }
}
