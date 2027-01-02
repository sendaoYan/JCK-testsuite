/*
 * @test
 * @summary JLS 5.1.9 (Java SE 27): use of an unchecked conversion (raw class or
 *          raw array type to a parameterized type) causes a compile-time
 *          unchecked warning unless suppressed.
 * @compile/fail/ref=UncheckedConversionWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror UncheckedConversionWarning.java
 */

import java.util.List;

class UncheckedConversionWarning {
    void m(List raw, List[] rawArr) {
        List<String> ls = raw;           // unchecked warning: raw List -> List<String>
        List<String>[] lsArr = rawArr;   // unchecked warning: raw List[] -> List<String>[]
    }
}
