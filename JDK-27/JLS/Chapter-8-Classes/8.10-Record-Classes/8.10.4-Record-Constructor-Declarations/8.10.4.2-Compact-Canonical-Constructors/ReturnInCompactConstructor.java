/*
 * @test
 * @summary JLS 8.10.4.2: the body of a compact constructor must not contain a
 *          return statement.
 * @compile/fail/ref=ReturnInCompactConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnInCompactConstructor.java
 */

record ReturnInCompactConstructor(int x) {
    ReturnInCompactConstructor {
        return;   // error: return not allowed in compact constructor
    }
}
