/*
 * @test
 * @summary JLS 16.1.9 (Java SE 8): V is definitely unassigned after a++ only
 *          if a is not V and V is definitely unassigned after the operand;
 *          because a is V, incrementing a final variable that is already
 *          assigned is a compile-time error.
 * @compile/fail/ref=IncrementFinalReassignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IncrementFinalReassignFail.java
 */

class IncrementFinalReassignFail {
    void m() {
        final int k = 0;
        k++;   // error: cannot assign a value to final variable k
    }
}
