/*
 * @test
 * @summary JLS 9.6.4.7 (Java SE 8): it is a compile-time error if a variable
 *          arity method declaration that is neither static nor final is
 *          annotated with SafeVarargs.
 * @compile/fail/ref=SafeVarargsOnInstanceNonFinalMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SafeVarargsOnInstanceNonFinalMethod.java
 */

import java.util.List;

class SafeVarargsOnInstanceNonFinalMethod {
    @SafeVarargs void m(List<String>... x) {}   // error: invalid SafeVarargs annotation on non-final instance method
}
