/*
 * @test
 * @summary JLS 9.4.3 (Java SE 8): it is a compile-time error for the body of a
 *          static method of an interface to reference the current object using
 *          the keyword this.
 * @compile/fail/ref=StaticMethodUsesThis.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticMethodUsesThis.java
 */

interface StaticMethodUsesThis {
    static void m() {
        this.toString();   // error: non-static variable this cannot be referenced from a static context
    }
}
