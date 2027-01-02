/*
 * @test
 * @summary JLS 8.10.4.2: it is a compile-time error for a record declaration to
 *          have more than one compact constructor declaration.
 * @compile/fail/ref=DuplicateCompactConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DuplicateCompactConstructor.java
 */

record DuplicateCompactConstructor(int x) {
    DuplicateCompactConstructor {}
    DuplicateCompactConstructor {}   // error: constructor already defined
}
