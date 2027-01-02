/*
 * @test
 * @summary JLS 9.6.4.7 (Java SE 8): it is a compile-time error if a fixed arity
 *          constructor declaration is annotated with SafeVarargs.
 * @compile/fail/ref=SafeVarargsOnFixedArityConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SafeVarargsOnFixedArityConstructor.java
 */

class SafeVarargsOnFixedArityConstructor {
    @SafeVarargs SafeVarargsOnFixedArityConstructor(int x) {}   // error: invalid SafeVarargs annotation on non-varargs constructor
}
