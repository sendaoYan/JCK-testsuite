/*
 * @test
 * @summary JLS 6.5.6.2: an interface field, a final field, and the final field
 *          length of an array denote values, not variables, so using them as
 *          the left-hand operand of ++ is a compile-time error.
 * @compile/fail/ref=ValueNotVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ValueNotVariable.java
 */

interface I { int K = 1; }

class ValueNotVariable {
    final int finalF = 1;

    void m(int[] a) {
        I.K++;         // error: cannot assign a value to final variable K
        finalF++;      // error: cannot assign a value to final variable finalF
        a.length++;    // error: cannot assign a value to final variable length
    }
}
