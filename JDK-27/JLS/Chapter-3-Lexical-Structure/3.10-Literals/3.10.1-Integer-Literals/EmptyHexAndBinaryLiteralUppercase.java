/*
 * @test
 * @summary JLS 3.10.1: 0X and 0B are valid hexadecimal and binary prefixes and
 *          must be followed by at least one digit; the bare uppercase prefixes
 *          0X and 0B are compile-time errors.
 * @compile/fail/ref=EmptyHexAndBinaryLiteralUppercase.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EmptyHexAndBinaryLiteralUppercase.java
 */
public class EmptyHexAndBinaryLiteralUppercase {
    int k = 0X;
    int l = 0B;
}
