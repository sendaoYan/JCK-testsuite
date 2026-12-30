/*
 * @test
 * @summary JLS 3.10.2 (Java SE 8): a hexadecimal floating-point literal
 *          requires a binary exponent (p/P); 0x1.0 without a binary exponent
 *          is malformed.
 * @compile/fail/ref=HexFloatRequiresExponent.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US HexFloatRequiresExponent.java
 */
public class HexFloatRequiresExponent {
    double x = 0x1.0;
}
