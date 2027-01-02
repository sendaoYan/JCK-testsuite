/*
 * @test
 * @summary JLS 6.2 / 3.8 (Java SE 27): the boolean literal true is not an
 *          identifier (nor a keyword), so it cannot be used as the name of a
 *          local variable.
 * @compile/fail/ref=BooleanNullLiteralsNotIdentifiers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BooleanNullLiteralsNotIdentifiers.java
 */

class BooleanNullLiteralsNotIdentifiers {
    void m() {
        int true = 1;   // error: <identifier> expected
    }
}
