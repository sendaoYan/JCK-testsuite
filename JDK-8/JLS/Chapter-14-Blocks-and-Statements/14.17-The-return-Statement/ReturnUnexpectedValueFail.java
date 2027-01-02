/*
 * @test
 * @summary JLS 14.17 (Java SE 8): a return statement with an Expression must be
 *          contained in a method declared to return a value or in a lambda
 *          expression; it is a compile-time error in a void method.
 * @compile/fail/ref=ReturnUnexpectedValueFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnUnexpectedValueFail.java
 */

class ReturnUnexpectedValueFail {
    void d() {
        return 1;   // error: unexpected return value
    }
}
