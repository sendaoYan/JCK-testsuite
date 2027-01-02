/*
 * @test
 * @summary JLS 5.6: in a numeric choice context (the second or third operand
 *          of a conditional expression), if a constant int operand is not
 *          representable in byte, the promoted type becomes int, so assigning
 *          the conditional expression to byte is a compile-time error.
 * @compile/fail/ref=NumericConditionalOverflow.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NumericConditionalOverflow.java
 */

class NumericConditionalOverflow {
    void m(byte b) {
        // 128 is not representable in byte, so the promoted type is int.
        byte q = true ? b : 128;   // error: possible lossy conversion from int to byte
    }
}
