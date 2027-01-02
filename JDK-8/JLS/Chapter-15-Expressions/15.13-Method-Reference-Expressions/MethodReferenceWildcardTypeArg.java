/*
 * @test
 * @summary JLS 15.13 (Java SE 8): "If TypeArguments is present to the right
 *          of ::, then it is a compile-time error if any of the type
 *          arguments are wildcards (§4.5.1)."
 * @compile/fail/ref=MethodReferenceWildcardTypeArg.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceWildcardTypeArg.java
 */

import java.util.List;
import java.util.function.Supplier;

class MethodReferenceWildcardTypeArg {
    Supplier<List<?>> s = java.util.Collections::<?>emptyList;   // error: wildcard type argument after ::
}
