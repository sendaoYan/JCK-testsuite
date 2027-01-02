/*
 * @test
 * @summary JLS 14.14.2: for a raw Iterable the element type R is Object; javac
 *          rejects declaring the loop variable as String with an incompatible
 *          types error (Object cannot be converted to String), rather than the
 *          unchecked warning one might expect from an unchecked conversion.
 * @compile/fail/ref=RawIterableStringElementFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RawIterableStringElementFail.java
 */

import java.util.List;

class RawIterableStringElementFail {
    void m(List raw) {
        for (String s : raw) { }
    }
}
