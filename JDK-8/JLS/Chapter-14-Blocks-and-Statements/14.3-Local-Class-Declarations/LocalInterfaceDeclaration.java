/*
 * @test
 * @summary JLS 8 (Java SE 8) 14.3: local interface declarations are not
 *          permitted; they became legal only in Java SE 16.  A local
 *          interface is a compile-time error under the Java SE 8 language.
 * @compile/fail/ref=LocalInterfaceDeclaration.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalInterfaceDeclaration.java
 */

class LocalInterfaceDeclaration {
    void m() {
        interface I { }   // error: interface not allowed here
    }
}
