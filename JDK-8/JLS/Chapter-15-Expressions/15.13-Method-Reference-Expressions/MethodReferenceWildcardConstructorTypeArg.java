/*
 * @test
 * @summary JLS 15.13 (Java SE 8): for ClassType :: new, "If ClassType denotes
 *          a parameterized type (§4.5), then it is a compile-time error if
 *          any of its type arguments are wildcards."
 * @compile/fail/ref=MethodReferenceWildcardConstructorTypeArg.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceWildcardConstructorTypeArg.java
 */

import java.util.ArrayList;
import java.util.function.Supplier;

class MethodReferenceWildcardConstructorTypeArg {
    Supplier<ArrayList<?>> s = ArrayList<?>::new;   // error: type argument ? is not allowed here
}
