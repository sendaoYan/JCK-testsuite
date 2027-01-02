/*
 * @test
 * @summary JLS 4.12.1: a variable of a primitive type always holds a primitive
 *          value of that exact primitive type; assigning a constant outside
 *          the range of byte or a long value to an int without a cast is a
 *          compile-time error (possible lossy conversion).
 * @compile/fail/ref=PrimitiveVariableLossyFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PrimitiveVariableLossyFail.java
 */

class PrimitiveVariableLossyFail {
    void m(long l) {
        byte b = 128;
        int i = l;
    }
}
