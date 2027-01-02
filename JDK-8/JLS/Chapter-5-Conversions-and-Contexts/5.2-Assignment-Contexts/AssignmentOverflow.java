/*
 * @test
 * @summary JLS 5.2 (Java SE 8): a constant expression must be representable in the
 *          target type for the implicit narrowing conversion to apply. Values just
 *          outside the byte/short/char ranges, and a narrowing conversion combined
 *          with boxing to Byte, are compile-time errors.
 * @compile/fail/ref=AssignmentOverflow.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AssignmentOverflow.java
 */

class AssignmentOverflow {
    byte b = 128;        // error: 128 is not representable in byte
    byte bNeg = -129;    // error: -129 is not representable in byte
    short s = 32768;     // error: 32768 is not representable in short
    char c = 65536;      // error: 65536 is not representable in char
    Byte boxed = 128;    // error: narrowing then boxing is not an assignment conversion
}
