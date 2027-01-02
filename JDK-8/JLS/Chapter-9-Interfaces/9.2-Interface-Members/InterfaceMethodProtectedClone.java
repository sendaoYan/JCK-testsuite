/*
 * @test
 * @summary JLS 9.2/9.4 (Java SE 8): every method declared in an interface is
 *          implicitly public; the protected modifier is not allowed on an
 *          interface method declaration.
 * @compile/fail/ref=InterfaceMethodProtectedClone.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceMethodProtectedClone.java
 */

interface InterfaceMethodProtectedClone {
    protected Object clone();   // error: modifier protected not allowed here
}
