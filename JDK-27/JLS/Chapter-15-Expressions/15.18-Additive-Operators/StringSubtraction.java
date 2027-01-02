/*
 * @test
 * @summary JLS 15.18.1: the binary - operator is numeric only; String
 *          operands are a compile-time error.
 * @compile/fail/ref=StringSubtraction.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StringSubtraction.java
 */

class StringSubtraction {
    String m() { return "a" - "b"; }
}
