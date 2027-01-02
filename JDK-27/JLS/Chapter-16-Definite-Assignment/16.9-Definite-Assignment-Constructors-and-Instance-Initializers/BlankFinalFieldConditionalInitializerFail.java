/*
 * @test
 * @summary JLS 16.9: a blank final field that is only conditionally assigned in
 *          an instance initializer is not definitely assigned before the
 *          epilogue of the constructor, which is a compile-time error.
 * @compile/fail/ref=BlankFinalFieldConditionalInitializerFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalFieldConditionalInitializerFail.java
 */

class BlankFinalFieldConditionalInitializerFail {
    static boolean b;
    final int f;
    {
        if (b) f = 1;
    }
    BlankFinalFieldConditionalInitializerFail() {
    }
}
