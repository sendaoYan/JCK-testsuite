/*
 * @test
 * @summary JLS 15.13 (Java SE 8): "If a method reference expression has the
 *          form super :: Identifier ... it is a compile-time error if the
 *          expression occurs in a static context."
 * @compile/fail/ref=MethodReferenceSuperInStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceSuperInStaticContext.java
 */

class MrBase {
    void m() { }
}

class MethodReferenceSuperInStaticContext extends MrBase {
    static Runnable r = super::m;   // error: non-static variable super cannot be referenced from a static context
}
