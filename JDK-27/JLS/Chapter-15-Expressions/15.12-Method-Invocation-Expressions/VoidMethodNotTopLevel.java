/*
 * @test
 * @summary JLS 15.12.3: if the compile-time declaration of a method invocation
 *          is void, the invocation must be a top level expression (an
 *          expression statement or a for-init/for-update part), otherwise a
 *          compile-time error occurs.
 * @compile/fail/ref=VoidMethodNotTopLevel.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VoidMethodNotTopLevel.java
 */

class VoidMethodNotTopLevel {
    static void nothing() {}
    void test() {
        int x = nothing();   // error: void cannot be converted to int
    }
}
