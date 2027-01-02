/*
 * @test
 * @summary JLS 18.5.4 (Java SE 8): when neither of two generic applicable
 *          overloads can be inferred to be more specific than the other, the
 *          invocation is ambiguous and is a compile-time error.
 * @compile/fail/ref=GenericAmbiguousOverloadFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GenericAmbiguousOverloadFail.java
 */

import java.util.List;
import java.util.Set;

class GenericAmbiguousOverloadFail {
    static <T> void m(T a, List<T> b) {}
    static <T> void m(T a, Set<T> b) {}

    void x() {
        m(null, null);   // error: reference to m is ambiguous
    }
}
