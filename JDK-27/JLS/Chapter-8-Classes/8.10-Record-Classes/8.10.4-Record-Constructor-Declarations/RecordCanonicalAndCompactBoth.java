/*
 * @test
 * @summary JLS 8.10.4: it is a compile-time error for a record declaration to
 *          have both a normal constructor that qualifies as canonical and a
 *          compact constructor.
 * @compile/fail/ref=RecordCanonicalAndCompactBoth.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordCanonicalAndCompactBoth.java
 */
record RecordCanonicalAndCompactBoth(int x) {
    RecordCanonicalAndCompactBoth(int x) { this.x = x; }   // normal canonical constructor
    RecordCanonicalAndCompactBoth { }                      // error: duplicate canonical constructor
}
