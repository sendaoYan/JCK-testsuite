/*
 * @test
 * @summary JLS 4.11 (Java SE 8): no wildcard type arguments are permitted in
 *          the explicit type argument list to a method invocation expression;
 *          Collections.<?>emptyList() is rejected.
 * @compile/fail/ref=WildcardInExplicitTypeArgument.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardInExplicitTypeArgument.java
 */

import java.util.Collections;

class WildcardInExplicitTypeArgument {
    Object m() {
        return Collections.<?>emptyList();
    }
}
