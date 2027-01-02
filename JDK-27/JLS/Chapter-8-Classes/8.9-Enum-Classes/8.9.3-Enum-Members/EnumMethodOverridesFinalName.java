/*
 * @test
 * @summary JLS 8.9.3: an enum declaration cannot contain a method that overrides
 *          a final method of class Enum, such as name().
 * @compile/fail/ref=EnumMethodOverridesFinalName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumMethodOverridesFinalName.java
 */
enum EnumMethodOverridesFinalName {
    A;
    public final String name() { return null; }   // error: cannot override final method of Enum
}
