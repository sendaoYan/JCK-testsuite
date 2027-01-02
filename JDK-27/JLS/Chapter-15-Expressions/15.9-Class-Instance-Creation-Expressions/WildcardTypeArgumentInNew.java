/*
 * @test
 * @summary JLS 15.9.1: if ClassOrInterfaceTypeToInstantiate ends with
 *          TypeArguments, it must denote a well-formed parameterized type;
 *          a wildcard type argument is a compile-time error.
 * @compile/fail/ref=WildcardTypeArgumentInNew.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US WildcardTypeArgumentInNew.java
 */

import java.util.ArrayList;

class WildcardTypeArgumentInNew {
    Object o = new ArrayList<?>();
}
