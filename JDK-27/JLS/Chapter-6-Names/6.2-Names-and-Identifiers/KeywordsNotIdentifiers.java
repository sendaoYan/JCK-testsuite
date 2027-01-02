/*
 * @test
 * @summary JLS 6.2 / 3.8 (Java SE 27): a keyword such as class is not an
 *          identifier, so it cannot be used as the name of a local variable.
 * @compile/fail/ref=KeywordsNotIdentifiers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US KeywordsNotIdentifiers.java
 */

class KeywordsNotIdentifiers {
    void m() {
        int class = 1;   // error: <identifier> expected (class is a keyword)
    }
}
