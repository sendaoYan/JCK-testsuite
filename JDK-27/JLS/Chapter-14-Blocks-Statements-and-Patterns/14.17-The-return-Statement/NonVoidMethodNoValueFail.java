/*
 * @test
 * @summary JLS 14.17: it is a compile-time error if the return target of a
 *          return statement with no value is a method not declared void.
 * @compile/fail/ref=NonVoidMethodNoValueFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NonVoidMethodNoValueFail.java
 */

class NonVoidMethodNoValueFail {
    int m() {
        return;
    }
}
