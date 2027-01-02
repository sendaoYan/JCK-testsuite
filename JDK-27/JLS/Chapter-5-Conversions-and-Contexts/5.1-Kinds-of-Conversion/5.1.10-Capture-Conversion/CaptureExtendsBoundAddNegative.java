/*
 * @test
 * @summary JLS 5.1.10: capture of ? extends Number has upper bound Number, so
 *          an Integer cannot be added to a List<? extends Number>.
 * @compile/fail/ref=CaptureExtendsBoundAddNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CaptureExtendsBoundAddNegative.java
 */

import java.util.List;

class CaptureExtendsBoundAddNegative {
    void m(List<? extends Number> ln) {
        ln.add(1);   // error: no applicable add method for List<capture of ? extends Number>
    }
}
