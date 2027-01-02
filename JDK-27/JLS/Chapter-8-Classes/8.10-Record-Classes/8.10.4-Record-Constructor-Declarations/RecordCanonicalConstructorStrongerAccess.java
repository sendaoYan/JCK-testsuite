/*
 * @test
 * @summary JLS 8.10.4: an explicitly declared canonical constructor must provide
 *          at least as much access as the record class; a public record requires
 *          a public canonical constructor.
 * @compile/fail/ref=RecordCanonicalConstructorStrongerAccess.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordCanonicalConstructorStrongerAccess.java
 */
public record RecordCanonicalConstructorStrongerAccess(int x) {
    private RecordCanonicalConstructorStrongerAccess { }   // error: stronger access required
}
