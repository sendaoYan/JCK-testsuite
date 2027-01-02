/*
 * @test
 * @summary JLS 8.9.2: it is a compile-time error if an enum declaration has an
 *          abstract method as a member unless it has at least one enum constant
 *          and all constants provide concrete implementations.
 * @compile/fail/ref=EnumAbstractMethodNoConstants.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumAbstractMethodNoConstants.java
 */
enum EnumAbstractMethodNoConstants {
    ;
    abstract void m();   // error: abstract method with no enum constants
}
