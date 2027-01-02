/*
 * @test
 * @summary JLS 3.10.2 (Java SE 8): the exponent of a hexadecimal
 *          floating-point literal is mandatory and consists of p/P followed
 *          by an optionally signed integer; 0x1p has no exponent digits and
 *          is malformed.
 * @compile/fail/ref=HexFloatExponentMissingDigits.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US HexFloatExponentMissingDigits.java
 */
public class HexFloatExponentMissingDigits {
    double d = 0x1p;
}
