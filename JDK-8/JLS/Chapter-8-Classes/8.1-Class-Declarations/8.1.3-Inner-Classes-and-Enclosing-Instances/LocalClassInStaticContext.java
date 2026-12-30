/*
 * @test
 * @summary JLS 8.1.3 (Java SE 8): instance variables of an enclosing class are not available
 *          inside a local class declared in a static context.
 * @compile/fail/ref=LocalClassInStaticContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalClassInStaticContext.java
 */

class Outer {
    int i = 100;

    static void classMethod() {
        final int l = 200;
        class LocalClassInStaticContext {
            int k = i;   // error: non-static variable i
            int m = l;   // OK
        }
    }
}
