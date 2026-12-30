/*
 * @test
 * @summary JLS 8.7 (Java SE 8): a static initializer introduces a static context, so
 *          the keyword this is prohibited there.
 * @compile/fail/ref=StaticInitializerCannotUseThis.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticInitializerCannotUseThis.java
 */

class StaticInitializerCannotUseThis {
    static {
        this.toString();   // error: non-static variable this cannot be referenced
    }
}
