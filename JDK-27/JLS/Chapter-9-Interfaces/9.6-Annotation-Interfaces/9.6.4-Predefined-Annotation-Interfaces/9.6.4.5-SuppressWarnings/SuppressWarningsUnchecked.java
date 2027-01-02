/*
 * @test
 * @summary JLS 9.6.4.5: SuppressWarnings("unchecked") suppresses unchecked
 *          warnings arising from a raw-type use, while the same use in an
 *          unannotated control class still produces a warning.
 * @compile/ref=SuppressWarningsUnchecked.out -XDrawDiagnostics -Xlint:unchecked -J-Duser.language=en -J-Duser.country=US SuppressWarningsUnchecked.java
 */

import java.util.ArrayList;
import java.util.List;

class SuppressWarningsUnchecked {
    @SuppressWarnings("unchecked")
    void m() {
        List raw = new ArrayList();
        raw.add("x");
    }
}

class UncheckedControl {
    void m() {
        List raw = new ArrayList();
        raw.add("x");
    }
}
