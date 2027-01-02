/*
 * @test
 * @summary JLS 14.14.2: the VariableDeclaratorList of an enhanced for header
 *          must consist of a single VariableDeclarator.
 * @compile/fail/ref=EnhancedForMultipleDeclaratorsFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnhancedForMultipleDeclaratorsFail.java
 */

class EnhancedForMultipleDeclaratorsFail {
    void m(int[] a) {
        for (int x, y : a) { }
    }
}
