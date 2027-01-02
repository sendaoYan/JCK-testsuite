/*
 * @test
 * @summary JLS 8.9.2 (Java SE 8): it is a compile-time error to refer to a
 *          static field of an enum type from an instance variable initializer
 *          expression of the enum type unless the field is a constant variable.
 * @compile/fail/ref=EnumInstanceVariableInitializerIllegalStaticFieldReference.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnumInstanceVariableInitializerIllegalStaticFieldReference.java
 */

enum EnumInstanceVariableInitializerIllegalStaticFieldReference {
    A;
    int x = staticField.length;   // error: illegal reference to static field from initializer
    static int[] staticField = new int[1];
}
