/*
 * @test
 * @summary JLS 4.10 (Java SE 8): "Subtyping does not extend through
 *          parameterized types: T <: S does not imply that C<T> <: C<S>."
 *          Even though String <: Object, List<String> is not a subtype of
 *          List<Object>.
 * @compile/fail/ref=InvariantParameterizedTypes.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InvariantParameterizedTypes.java
 */

import java.util.ArrayList;
import java.util.List;

class InvariantParameterizedTypes {
    void m() {
        List<String> ls = new ArrayList<String>();
        List<Object> lo = ls;   // error: List<String> is not List<Object>
    }
}
