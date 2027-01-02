/*
 * @test
 * @summary JLS 15.8.4/8.1.3: a qualified this expression O.this cannot occur
 *          in a static context; inside a static method of a nested class it
 *          is a compile-time error.
 * @compile/fail/ref=QualifiedThisInStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedThisInStaticContext.java
 */

class QualifiedThisInStaticContext {
    int x;
    class Inner {
        static int m() { return QualifiedThisInStaticContext.this.x; }
    }
}
