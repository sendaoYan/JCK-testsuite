/*
 * @test
 * @summary JLS 16.2.4 (Java SE 8): in a local variable declaration with
 *          multiple declarators, a variable declared without an initializer
 *          is not definitely assigned before a later initializer in the same
 *          declaration, so "int a, b = a;" is a compile-time error.
 * @compile/fail/ref=MultiDeclaratorUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MultiDeclaratorUnassignedFail.java
 */

class MultiDeclaratorUnassignedFail {
    void m() {
        int a, b = a;   // error: variable a might not have been initialized
    }
}
