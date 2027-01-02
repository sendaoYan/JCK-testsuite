/*
 * @test
 * @summary JLS 9.6.4.7: it is a compile-time error if a variable arity method
 *          declaration that is neither static nor final nor private is
 *          annotated with SafeVarargs.
 * @compile/fail/ref=SafeVarargsNonStaticMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SafeVarargsNonStaticMethod.java
 */

class SafeVarargsNonStaticMethod {
    @SafeVarargs
    void m(String... s) {}
}
