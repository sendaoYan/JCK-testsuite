/*
 * @test
 * @summary JLS 16.1.9 (Java SE 8): the operand of ++/-- must be definitely
 *          assigned before the expression; incrementing an unassigned local
 *          variable is a compile-time error.
 * @compile/fail/ref=PostfixIncrementUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PostfixIncrementUnassignedFail.java
 */

class PostfixIncrementUnassignedFail {
    void m() {
        int x;
        x++;   // error: variable x might not have been initialized
    }
}
