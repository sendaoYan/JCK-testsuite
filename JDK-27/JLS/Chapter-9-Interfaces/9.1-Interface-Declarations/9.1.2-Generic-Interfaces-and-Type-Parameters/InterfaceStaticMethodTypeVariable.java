/*
 * @test
 * @summary JLS 9.1.2: references to an interface's type parameter from a static
 *          context are restricted; a static interface method cannot refer to the
 *          interface's type variable.
 * @compile/fail/ref=InterfaceStaticMethodTypeVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceStaticMethodTypeVariable.java
 */

interface InterfaceStaticMethodTypeVariable<T> {
    static T m() { return null; }   // error: T cannot be referenced from static context
}
