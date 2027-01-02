/*
 * @test
 * @summary JLS 5.1.9 (Java SE 8): an unchecked conversion is permitted, but a
 *          raw-to-wildcard-parameterized assignment (List -> List<?>) does not
 *          produce an unchecked warning under -Xlint:unchecked.
 * @compile -Xlint:unchecked -Werror UncheckedConversionNoWarning.java
 */

import java.util.ArrayList;
import java.util.List;

class UncheckedConversionNoWarning {
    void m() {
        List raw = new ArrayList();
        List<?> lq = raw;   // no unchecked warning: wildcard-parameterized target
    }
}
