/*
 * @test
 * @summary JLS 3.8: yield is excluded from UnqualifiedMethodIdentifier, so an
 *          invocation of a method named yield by its simple name is a
 *          compile-time error (it is parsed as a yield statement).
 * @compile/fail/ref=YieldUnqualifiedInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US YieldUnqualifiedInvocation.java
 */
public class YieldUnqualifiedInvocation {
    int yield() { return 1; }
    void m() { yield(); }
}
