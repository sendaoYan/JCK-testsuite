/*
 * @test
 * @summary JLS 16.1.10 (Java SE 8): V is [un]assigned before the right-hand
 *          operand of a binary operator iff it is [un]assigned after the
 *          left-hand operand; the left operand x is not assigned before the
 *          right operand assigns it.
 * @compile/fail/ref=BinaryRightOperandUnassignedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BinaryRightOperandUnassignedFail.java
 */

class BinaryRightOperandUnassignedFail {
    void m() {
        int x;
        int y = x + (x = 1);   // error: variable x might not have been initialized
    }
}
