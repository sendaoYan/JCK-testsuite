/*
 * @test
 * @summary JLS 8.4.1: if the declared type of a variable arity parameter has a
 *          non-reifiable element type, a compile-time unchecked warning occurs
 *          for the declaration of the variable arity method.
 * @compile/ref=VarargsUncheckedWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked VarargsUncheckedWarning.java
 */

class VarargsUncheckedWarning {
    static <T> void f(T... xs) { }   // warning: non-reifiable varargs type T
}
