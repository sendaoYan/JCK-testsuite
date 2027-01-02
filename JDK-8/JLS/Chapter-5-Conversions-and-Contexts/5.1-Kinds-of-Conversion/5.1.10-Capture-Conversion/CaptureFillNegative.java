/*
 * @test
 * @summary JLS 5.1.10 (Java SE 8): List<?> is not a subtype of List<T> for any
 *          T; capture conversion gives the wildcard a fresh type variable, so
 *          Collections.fill(l, new Object()) on a List<?> is not applicable
 *          (the spec's motivating example of why List<?> is not a List<T>).
 * @compile/fail/ref=CaptureFillNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CaptureFillNegative.java
 */

import java.util.Collections;
import java.util.List;

class CaptureFillNegative {
    void m(List<?> l) {
        Collections.fill(l, new Object());
    }
}
