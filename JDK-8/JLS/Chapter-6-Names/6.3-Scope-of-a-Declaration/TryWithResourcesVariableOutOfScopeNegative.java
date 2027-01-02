/*
 * @test
 * @summary JLS 6.3 (Java SE 8): the scope of a variable declared in the
 *          ResourceSpecification of a try-with-resources statement is the
 *          remainder of the ResourceSpecification and the try block, so the
 *          variable is not in scope after the try statement.
 * @compile/fail/ref=TryWithResourcesVariableOutOfScopeNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TryWithResourcesVariableOutOfScopeNegative.java
 */

import java.io.ByteArrayInputStream;
import java.io.IOException;

class TryWithResourcesVariableOutOfScopeNegative {
    void m() throws IOException {
        try (ByteArrayInputStream in = new ByteArrayInputStream(new byte[0])) { }
        Object o = in;   // error: cannot find symbol variable in
    }
}
