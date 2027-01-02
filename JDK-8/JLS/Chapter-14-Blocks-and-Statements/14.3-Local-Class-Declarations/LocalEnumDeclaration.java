/*
 * @test
 * @summary JLS 8 (Java SE 8) 14.3: local enum declarations are not permitted;
 *          they became legal only in Java SE 16.  A local enum is a
 *          compile-time error under the Java SE 8 language.
 * @compile/fail/ref=LocalEnumDeclaration.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalEnumDeclaration.java
 */

class LocalEnumDeclaration {
    void m() {
        enum E { A }   // error: enum types must not be local
    }
}
