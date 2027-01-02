/*
 * @test
 * @summary JLS 16.1.9: the operand of a prefix or postfix increment/decrement
 *          must be definitely assigned before the operator (the old value is
 *          read), so incrementing an unassigned local variable is a
 *          compile-time error.
 * @compile/fail/ref=IncrementDecrementUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IncrementDecrementUnassignedFail.java
 */

class IncrementDecrementUnassignedFail {
    void m() {
        int x;
        x++;      // error: variable x might not have been initialized
        int y;
        ++y;      // error: variable y might not have been initialized
    }
}
