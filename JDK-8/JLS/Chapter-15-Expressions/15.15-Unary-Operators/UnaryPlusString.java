/*
 * @test
 * @summary JLS 15.15.3 (Java SE 8): the type of the operand of unary + must be
 *          convertible to a primitive numeric type; a String operand is a
 *          compile-time error.
 * @compile/fail/ref=UnaryPlusString.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnaryPlusString.java
 */

class UnaryPlusString {
    int m() { return +"s"; }
}
