/*
 * @test
 * @summary JLS 15.9.2 (Java SE 8): an unqualified class instance creation of
 *          an inner member class that occurs in a static context is a
 *          compile-time error.
 * @compile/fail/ref=InnerMemberInStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InnerMemberInStaticContext.java
 */

class In {
    class M { }
}

class InnerMemberInStaticContext {
    static Object s() {
        return new In.M();   // error: an enclosing instance that contains In.M is required
    }
}
