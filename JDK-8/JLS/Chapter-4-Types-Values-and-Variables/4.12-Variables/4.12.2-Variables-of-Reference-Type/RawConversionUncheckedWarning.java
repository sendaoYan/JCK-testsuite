/*
 * @test
 * @summary JLS 4.12.2 (Java SE 8): assignment from an expression of a raw type
 *          to a variable of a parameterized type gives rise to a compile-time
 *          unchecked warning (unchecked conversion).
 * @compile/fail/ref=RawConversionUncheckedWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror RawConversionUncheckedWarning.java
 */

import java.util.ArrayList;
import java.util.List;

class RawConversionUncheckedWarning {
    void m() {
        List l = new ArrayList<Number>();
        List<String> ls = l;   // unchecked conversion warning
    }
}
