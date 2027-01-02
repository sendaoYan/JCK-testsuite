/*
 * @test
 * @summary JLS 9.4.3 (Java SE 8): it is a compile-time error for the body of a
 *          static method of an interface to reference the current object using
 *          the keyword super.
 * @compile/fail/ref=StaticMethodUsesSuper.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US StaticMethodUsesSuper.java
 */

interface StaticMethodUsesSuper {
    static void m() {
        super.hashCode();   // error: cannot find symbol super
    }
}
