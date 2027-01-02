/*
 * @test
 * @summary JLS 4.11 (Java SE 8): in an unqualified class instance creation
 *          expression the class type to be instantiated may not have wildcard
 *          type arguments; new ArrayList<?>() is a compile-time error.
 * @compile/fail/ref=WildcardInNew.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardInNew.java
 */

import java.util.ArrayList;
import java.util.List;

class WildcardInNew {
    void m() {
        List<?> x = new ArrayList<?>();
    }
}
