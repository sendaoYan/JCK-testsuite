/*
 * @test
 * @summary JLS 5.1.10: capture of ? super Integer has lower bound Integer and
 *          upper bound Object, so reading from List<? super Integer> yields
 *          the capture type, which is not convertible to Integer.
 * @compile/fail/ref=CaptureSuperBoundGetNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CaptureSuperBoundGetNegative.java
 */

import java.util.List;

class CaptureSuperBoundGetNegative {
    void m(List<? super Integer> li) {
        Integer x = li.get(0);   // error: capture of ? super Integer to Integer
    }
}
