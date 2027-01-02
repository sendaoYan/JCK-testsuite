/*
 * @test
 * @summary JLS 14.17: it is a compile-time error if the return target of a
 *          return statement with a value is a method declared void.
 * @compile/fail/ref=VoidMethodReturnsValueFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US VoidMethodReturnsValueFail.java
 */

class VoidMethodReturnsValueFail {
    void m() {
        return 1;
    }
}
