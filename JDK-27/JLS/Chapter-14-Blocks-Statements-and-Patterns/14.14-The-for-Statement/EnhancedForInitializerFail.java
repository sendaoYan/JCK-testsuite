/*
 * @test
 * @summary JLS 14.14.2: the VariableDeclarator of an enhanced for header must
 *          have no initializer.
 * @compile/fail/ref=EnhancedForInitializerFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EnhancedForInitializerFail.java
 */

class EnhancedForInitializerFail {
    void m(int[] a) {
        for (int x = 0 : a) { }
    }
}
