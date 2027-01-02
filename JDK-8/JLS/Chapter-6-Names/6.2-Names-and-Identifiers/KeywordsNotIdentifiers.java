/*
 * @test
 * @summary JLS 6.2 (Java SE 8): keywords are not identifiers, so a keyword such
 *          as class cannot be used as the name of a variable (here a field).
 * @compile/fail/ref=KeywordsNotIdentifiers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US KeywordsNotIdentifiers.java
 */

class KeywordsNotIdentifiers {
    int class;   // error: <identifier> expected (class is a keyword)
}
