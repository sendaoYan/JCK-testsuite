/*
 * @test
 * @summary JLS 15.8.3 (Java SE 8): "It is a compile-time error if a this
 *          expression occurs in a static context."
 * @compile/fail/ref=ThisInStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ThisInStaticContext.java
 */

class ThisInStaticContext {
    int x = 1;
    static int m() {
        return this.x;   // error: non-static variable this cannot be referenced from a static context
    }
}
