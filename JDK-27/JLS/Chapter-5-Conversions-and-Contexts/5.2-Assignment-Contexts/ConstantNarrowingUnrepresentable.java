/*
 * @test
 * @summary JLS 5.2: implicit narrowing of an int constant expression in an
 *          assignment context requires the value to be representable in the
 *          target type; narrowing followed by boxing to Byte also requires the
 *          value to be representable in byte.
 * @compile/fail/ref=ConstantNarrowingUnrepresentable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstantNarrowingUnrepresentable.java
 */

class ConstantNarrowingUnrepresentable {
    void m() {
        Byte b = 128;       // error: 128 is not representable in byte
        byte b2 = 128;      // error: 128 is not representable in byte
        char c = -1;        // error: -1 is not representable in char
        char c2 = 65536;    // error: 65536 is not representable in char
    }
}
