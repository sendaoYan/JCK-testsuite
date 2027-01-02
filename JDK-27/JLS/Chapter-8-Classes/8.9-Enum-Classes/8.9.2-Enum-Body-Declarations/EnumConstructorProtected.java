/*
 * @test
 * @summary JLS 8.9.2: it is a compile-time error if a constructor declaration in
 *          an enum declaration is protected.
 * @compile/fail/ref=EnumConstructorProtected.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumConstructorProtected.java
 */
enum EnumConstructorProtected {
    A;
    protected EnumConstructorProtected() {}   // error: modifier protected not allowed here
}
