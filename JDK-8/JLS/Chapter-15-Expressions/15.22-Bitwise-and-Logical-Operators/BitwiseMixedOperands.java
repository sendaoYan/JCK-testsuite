/*
 * @test
 * @summary JLS 15.22 (Java SE 8): the bitwise and logical operators &, ^ and |
 *          may be used on two numeric operands or two boolean operands; mixing
 *          an int and a boolean is a compile-time error.
 * @compile/fail/ref=BitwiseMixedOperands.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BitwiseMixedOperands.java
 */

class BitwiseMixedOperands {
    int m() { return 1 & true; }
}
