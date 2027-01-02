/*
 * @test
 * @summary JLS 16.2.3: a local class declaration does not change definite
 *          assignment; a variable unassigned before the declaration is still
 *          unassigned after it.
 * @compile/fail/ref=LocalClassDeclarationUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassDeclarationUnassignedFail.java
 */

class LocalClassDeclarationUnassignedFail {
    int m() {
        int x;
        class C { }
        return x;   // error: variable x might not have been initialized
    }
}
