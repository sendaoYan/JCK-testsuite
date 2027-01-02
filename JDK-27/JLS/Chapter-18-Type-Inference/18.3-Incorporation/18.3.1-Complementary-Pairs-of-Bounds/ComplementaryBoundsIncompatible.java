/*
 * @test
 * @summary JLS 18.3.1: complementary bounds alpha = S and T <: alpha imply
 *          T <: S; when T is not a subtype of S the inferred bound set
 *          contains false and the invocation is rejected.
 * @compile/fail/ref=ComplementaryBoundsIncompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ComplementaryBoundsIncompatible.java
 */

import java.util.ArrayList;
import java.util.List;

class ComplementaryBoundsIncompatible {
    static <T> void m(T a, List<T> l) { }

    void test() {
        m("x", new ArrayList<Integer>());
    }
}
