/*
 * @test
 * @summary JLS 8.9.2: it is a compile-time error for an enum declaration to
 *          declare a finalizer (a finalize method).
 * @compile/fail/ref=EnumDeclaresFinalizer.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumDeclaresFinalizer.java
 */
enum EnumDeclaresFinalizer {
    A;
    protected void finalize() {}   // error: enum may not declare finalize
}
