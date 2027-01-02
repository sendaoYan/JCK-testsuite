/*
 * @test
 * @summary JLS 9.3 (Java SE 8): it is a compile-time error for an interface to
 *          declare two fields with the same name.
 * @compile/fail/ref=InterfaceFieldDuplicateName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceFieldDuplicateName.java
 */

interface InterfaceFieldDuplicateName {
    int A = 1;
    int A = 2;   // error: A is already defined
}
