/*
 * @test
 * @summary JLS 8.4.3.2: the declaration of a static method introduces a static
 *          context; the keyword super is prohibited there.
 * @compile/fail/ref=StaticMethodCannotUseSuper.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticMethodCannotUseSuper.java
 */

class StaticMethodCannotUseSuper {
    static int f() {
        return super.hashCode();   // error: non-static variable super cannot be referenced
    }
}
