/*
 * @test
 * @summary JLS 6.2 (Java SE 8): the boolean literals true/false and the null
 *          literal are not identifiers (nor keywords), so they cannot be used
 *          as the name of a declared entity (here fields).
 * @compile/fail/ref=BooleanNullLiteralsNotIdentifiers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US BooleanNullLiteralsNotIdentifiers.java
 */

class BooleanNullLiteralsNotIdentifiers {
    int true;    // error: <identifier> expected
    int false;   // error: <identifier> expected
    int null;    // error: <identifier> expected
}
