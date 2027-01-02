/*
 * @test
 * @summary JLS 15.22.1 (Java SE 8): the type of &, ^, or | is the promoted
 *          type of its operands; byte & byte has type int.  Returning such a
 *          non-constant expression from a method with return type byte is a
 *          compile-time error.
 * @compile/fail/ref=BitwiseBytePromotedToInt.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BitwiseBytePromotedToInt.java
 */

class BitwiseBytePromotedToInt {
    static byte m(byte a, byte b) { return a & b; }
}
