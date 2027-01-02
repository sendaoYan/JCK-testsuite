/*
 * @test
 * @summary JLS 5.1.9 (Java SE 8): a compile-time unchecked warning caused by
 *          an unchecked conversion is suppressed by the SuppressWarnings
 *          annotation (here on a local variable declaration and on a method).
 * @compile -Xlint:unchecked -Werror UncheckedConversionSuppressed.java
 */

import java.util.List;
import java.util.Map;

class UncheckedConversionSuppressed {
    void m(List rawList, Map rawMap) {
        @SuppressWarnings("unchecked")
        List<String> ls = rawList;
        @SuppressWarnings("unchecked")
        Map<String, Integer> ms = rawMap;
    }

    @SuppressWarnings("unchecked")
    List<String> f(List rawList) {
        return rawList;
    }
}
