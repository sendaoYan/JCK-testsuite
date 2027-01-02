/*
 * @test
 * @summary JLS 3.10.2: at least one digit is required in a floating-point
 *          literal; .e1 has no digit in either the whole-number or fraction
 *          part, and 0x.p1 is a hexadecimal floating-point literal with no
 *          hexadecimal digit.
 * @compile/fail/ref=FloatingPointLiteralNoDigits.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FloatingPointLiteralNoDigits.java
 */
public class FloatingPointLiteralNoDigits {
    float x = .e1;
    double y = 0x.p1;
}
