/*
 * @test
 * @summary JLS 5.1.10 (Java SE 8): capture conversion is not applied
 *          recursively. For List<List<?>>, get(0) has type List<?> whose
 *          element type cannot be passed to add, so
 *          ll.get(0).add(ll.get(0).get(0)) is a compile-time error.
 * @compile/fail/ref=CaptureNonRecursiveNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CaptureNonRecursiveNegative.java
 */

import java.util.List;

class CaptureNonRecursiveNegative {
    void m(List<List<?>> ll) {
        ll.get(0).add(ll.get(0).get(0));
    }
}
