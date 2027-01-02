/*
 * @test
 * @summary JLS 14.20.3 (Java SE 8): it is a compile-time error for a resource
 *          specification to declare two variables with the same name.
 * @compile/fail/ref=TryResourceDuplicateNameFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryResourceDuplicateNameFail.java
 */

import java.io.Reader;

class TryResourceDuplicateNameFail {
    void m() throws Exception {
        try (Reader r = null; Reader r = null) {   // error: variable r is already defined
        }
    }
}
