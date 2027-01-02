/*
 * @test
 * @summary JLS 5.1.9 (Java SE 8): a conversion from a raw type to a parameterized
 *          type (List -> List<String>) is an unchecked conversion and produces an
 *          unchecked warning under -Xlint:unchecked (an error with -Werror).
 * @compile/fail/ref=UncheckedConversionWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror UncheckedConversionWarning.java
 */

import java.util.ArrayList;
import java.util.List;

class UncheckedConversionWarning {
    void m() {
        List raw = new ArrayList();
        List<String> ls = raw;   // unchecked warning: raw List to List<String>
    }
}
