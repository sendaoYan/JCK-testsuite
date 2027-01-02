/*
 * @test
 * @summary JLS 8.9.2 (Java SE 8): it is a compile-time error for an enum
 *          declaration to declare a finalizer.
 * @compile/fail/ref=EnumDeclaresFinalize.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumDeclaresFinalize.java
 */

enum EnumDeclaresFinalize {
    A;
    public void finalize() {}   // error: enum may not declare finalize
}
