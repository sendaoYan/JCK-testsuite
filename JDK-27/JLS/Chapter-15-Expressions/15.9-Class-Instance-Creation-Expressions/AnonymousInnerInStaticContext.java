/*
 * @test
 * @summary JLS 15.9.2: if the class being instantiated is an anonymous class
 *          whose direct superclass S is an inner member class, and the class
 *          instance creation expression is unqualified in a static context,
 *          a compile-time error occurs (no enclosing instance exists).
 * @compile/fail/ref=AnonymousInnerInStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnonymousInnerInStaticContext.java
 */

class AnonymousInnerInStaticContext {
    class Inner { }
    static void m() {
        new Inner() { };
    }
}
