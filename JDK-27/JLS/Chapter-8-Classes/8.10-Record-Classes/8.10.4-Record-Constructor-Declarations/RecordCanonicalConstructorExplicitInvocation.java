/*
 * @test
 * @summary JLS 8.10.4.1: the body of a normal canonical constructor must not
 *          contain an explicit constructor invocation.
 * @compile/fail/ref=RecordCanonicalConstructorExplicitInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecordCanonicalConstructorExplicitInvocation.java
 */
record RecordCanonicalConstructorExplicitInvocation(int x) {
    RecordCanonicalConstructorExplicitInvocation(int x) {
        super();   // error: explicit constructor invocation not allowed
        this.x = x;
    }
}
