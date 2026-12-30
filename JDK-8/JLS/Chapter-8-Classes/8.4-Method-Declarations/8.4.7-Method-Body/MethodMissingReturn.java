/*
 * @test
 * @summary JLS 8.4.7 (Java SE 8): a method whose return type is not void must return a value
 *          on every path that completes normally.
 * @compile/fail/ref=MethodMissingReturn.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodMissingReturn.java
 */

class MethodMissingReturn {
    int m() {
        // no return statement
    }
}
