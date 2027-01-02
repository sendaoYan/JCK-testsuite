/*
 * @test
 * @summary JLS 18.2.4: two distinct capture conversions of wildcard types are
 *          not equal, so an equality constraint between them reduces to false;
 *          a generic method <T> void m(List<T>, List<T>) cannot be invoked with
 *          two List<?> or two List<? extends Number> arguments.
 * @compile/fail/ref=WildcardEqualityCapturesIncompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardEqualityCapturesIncompatible.java
 */

import java.util.List;

class WildcardEqualityCapturesIncompatible {
    static <T> void same(List<T> a, List<T> b) { }

    void m(List<?> a, List<?> b, List<? extends Number> c, List<? extends Number> d) {
        same(a, b);
        same(c, d);
    }
}
