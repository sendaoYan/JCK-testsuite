/*
 * @test
 * @summary JLS 16.9: a blank final field assigned in an instance initializer
 *          is definitely assigned before the epilogue of a constructor with no
 *          explicit constructor invocation, so assigning it again in the
 *          constructor body is a compile-time error.
 * @compile/fail/ref=BlankFinalFieldInitThenCtorAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BlankFinalFieldInitThenCtorAssignFail.java
 */

class BlankFinalFieldInitThenCtorAssignFail {
    final int f;
    {
        f = 1;
    }
    BlankFinalFieldInitThenCtorAssignFail() {
        f = 2;   // error: variable f might already have been assigned
    }
}
