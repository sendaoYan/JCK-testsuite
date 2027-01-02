/*
 * @test
 * @summary JLS 4.11: wildcard type arguments are not permitted in an explicit
 *          type argument list; Collections.<?>emptyList() is rejected by the
 *          parser.
 * @compile/fail/ref=WildcardInExplicitTypeArgument.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardInExplicitTypeArgument.java
 */

import java.util.Collections;

class WildcardInExplicitTypeArgument {
    Object m() {
        return Collections.<?>emptyList();
    }
}
