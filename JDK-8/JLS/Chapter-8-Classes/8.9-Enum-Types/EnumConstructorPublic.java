/*
 * @test
 * @summary JLS 8.9.2 (Java SE 8): it is a compile-time error if a constructor
 *          declaration in an enum declaration is public.
 * @compile/fail/ref=EnumConstructorPublic.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumConstructorPublic.java
 */

enum EnumConstructorPublic {
    A;
    public EnumConstructorPublic() {}   // error: modifier public not allowed here
}
