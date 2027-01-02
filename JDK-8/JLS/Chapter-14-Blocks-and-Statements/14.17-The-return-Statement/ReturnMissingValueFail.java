/*
 * @test
 * @summary JLS 14.17 (Java SE 8): a return statement with no Expression must be
 *          contained in a void method, a constructor, or a lambda expression;
 *          it is a compile-time error in a method declared to return a value.
 * @compile/fail/ref=ReturnMissingValueFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnMissingValueFail.java
 */

class ReturnMissingValueFail {
    int c() {
        return;   // error: missing return value
    }
}
