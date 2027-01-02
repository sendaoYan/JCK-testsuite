/*
 * @test
 * @summary JLS 8.7 (Java SE 8): it is a compile-time error for a static
 *          initializer to refer to a type variable declared outside it.
 * @compile/fail/ref=StaticInitializerTypeVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticInitializerTypeVariable.java
 */

class StaticInitializerTypeVariable<T> {
    static {
        T x = null;   // error: non-static type variable T in static context
    }
}
