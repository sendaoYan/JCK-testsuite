/*
 * @test
 * @summary JLS 8.4.1 (Java SE 8): if the declared type of a variable arity
 *          parameter has a non-reifiable element type, an unchecked warning
 *          occurs for the declaration of the variable arity method, and an
 *          unchecked warning occurs when the method is invoked with a
 *          non-reifiable array creation expression.
 * @compile/fail/ref=VarargsNonReifiableWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror VarargsNonReifiableWarning.java
 */
import java.util.ArrayList;
import java.util.List;

class VarargsNonReifiableWarning {
    void plain(List<String>... x) { }   // warning: non-reifiable varargs type
    void use() {
        plain(new ArrayList<String>());   // warning: generic array creation
    }
}
