/*
 * @test
 * @summary JLS 6.2: the boolean literal false and the null literal are not
 *          identifiers, so neither can be used as the name of a local variable.
 * @compile/fail/ref=FalseNullLiteralsNotIdentifiers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FalseNullLiteralsNotIdentifiers.java
 */

class FalseNullLiteralsNotIdentifiers {
    void m() {
        int false = 0;   // error: false is a literal, not an identifier
        int null = 0;    // error: null is a literal, not an identifier
    }
}
