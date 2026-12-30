/*
 * @test
 * @summary JLS 8.4.3.2 (Java SE 8): the declaration of a static method introduces a static
 *          context; the keyword this is prohibited there.
 * @compile/fail/ref=StaticMethodCannotUseThis.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticMethodCannotUseThis.java
 */

class StaticMethodCannotUseThis {
    static void m() {
        this.toString();   // error: non-static variable this cannot be referenced
    }
}
