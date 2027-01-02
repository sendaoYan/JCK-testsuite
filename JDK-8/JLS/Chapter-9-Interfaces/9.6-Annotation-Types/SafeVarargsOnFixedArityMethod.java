/*
 * @test
 * @summary JLS 9.6.4.7 (Java SE 8): it is a compile-time error if a fixed arity
 *          method declaration is annotated with SafeVarargs.
 * @compile/fail/ref=SafeVarargsOnFixedArityMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SafeVarargsOnFixedArityMethod.java
 */

class SafeVarargsOnFixedArityMethod {
    @SafeVarargs void m(int x) {}   // error: invalid SafeVarargs annotation on non-varargs method
}
