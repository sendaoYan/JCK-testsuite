/*
 * @test
 * @summary JLS 8.8.7 (Java SE 8): a return statement with an expression is prohibited
 *          in a constructor body.
 * @compile/fail/ref=ConstructorReturnValue.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorReturnValue.java
 */

class ConstructorReturnValue {
    ConstructorReturnValue() {
        return 1;   // error: cannot return a value from a constructor
    }
}
