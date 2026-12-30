/*
 * @test
 * @summary JLS 9.2: it is a compile-time error if an interface explicitly
 *          declares a method that is declared final in Object.
 * @compile/fail/ref=InterfaceDeclaresFinalObjectMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceDeclaresFinalObjectMethod.java
 */

interface InterfaceDeclaresFinalObjectMethod {
    Class<?> getClass();   // error: getClass() in Object is final
}
