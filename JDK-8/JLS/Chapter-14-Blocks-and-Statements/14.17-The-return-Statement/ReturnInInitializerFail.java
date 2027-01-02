/*
 * @test
 * @summary JLS 14.17 (Java SE 8): it is a compile-time error if a return
 *          statement is contained in an instance initializer or a static
 *          initializer.
 * @compile/fail/ref=ReturnInInitializerFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnInInitializerFail.java
 */

class ReturnInInitializerFail {
    int x = 1;
    {
        return;   // error: return outside method
    }
    static {
        return;   // error: return outside method
    }
}
