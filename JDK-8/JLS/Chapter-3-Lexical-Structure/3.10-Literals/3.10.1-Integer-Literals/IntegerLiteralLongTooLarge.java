/*
 * @test
 * @summary JLS 3.10.1 (Java SE 8): it is a compile-time error if a binary
 *          long literal does not fit in 64 bits, or if a decimal long literal
 *          is larger than 9223372036854775808L (2^63).
 * @compile/fail/ref=IntegerLiteralLongTooLarge.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IntegerLiteralLongTooLarge.java
 */
public class IntegerLiteralLongTooLarge {
    long i = 0b1_0000_0000_0000_0000_0000_0000_0000_0000_0000_0000_0000_0000_0000_0000_0000_0000L;
    long j = 9223372036854775809L;
}
