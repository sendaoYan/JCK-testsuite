/*
 * @test
 * @summary JLS 3.10.1 (Java SE 8): underscores are not allowed immediately after
 *          0x/0b, nor after the last digit of a numeral.
 * @compile/fail/ref=IntegerLiteralBadUnderscores.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IntegerLiteralBadUnderscores.java
 */

public class IntegerLiteralBadUnderscores {
    int a = 0x_1;       // underscore immediately after 0x (hex prefix)
    int b = 0b_1;       // underscore immediately after 0b (binary prefix)
    int c = 1_;         // underscore after the last digit (decimal)
    int d = 0x7fff_;    // underscore after the last hex digit
}
