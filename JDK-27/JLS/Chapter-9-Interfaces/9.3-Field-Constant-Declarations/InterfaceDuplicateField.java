/*
 * @test
 * @summary JLS 9.3: it is a compile-time error for the body of an interface
 *          declaration to declare two fields with the same name.
 * @compile/fail/ref=InterfaceDuplicateField.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceDuplicateField.java
 */

interface InterfaceDuplicateField {
    int X = 1;
    int X = 2;
}
