/*
 * @test
 * @summary JLS 16.8 (Java SE 8): a blank static final field is definitely
 *          unassigned before the leftmost static initializer and has the
 *          state after the preceding static initializer before any later
 *          one; assigning V in a second static initializer is therefore a
 *          compile-time error.
 * @compile/fail/ref=StaticInitializerBlankFinalReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticInitializerBlankFinalReassignFail.java
 */

class StaticInitializerBlankFinalReassignFail {
    static final int V;
    static { V = 1; }
    static { V = 2; }   // error: variable V might already have been assigned
}
