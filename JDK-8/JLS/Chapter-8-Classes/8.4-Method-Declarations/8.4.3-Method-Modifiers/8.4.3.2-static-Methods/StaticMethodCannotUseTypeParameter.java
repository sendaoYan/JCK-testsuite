/*
 * @test
 * @summary JLS 8.4.3.2 (Java SE 8): it is a compile-time error to use the name
 *          of a type parameter of any surrounding declaration in the header or
 *          body of a class method.
 * @compile/fail/ref=StaticMethodCannotUseTypeParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticMethodCannotUseTypeParameter.java
 */
class C<T> {
    static void m(T t) { }               // error: T in the method header
    static void n() { T x = null; }      // error: T in the method body
}
