/*
 * @test
 * @summary JLS 6.4 (Java SE 8): it is a compile-time error if the name of an
 *          exception parameter is used to declare a new variable within the
 *          block of the catch clause (unless declared inside a class
 *          declaration contained by that block).
 * @compile/fail/ref=RedeclareExceptionParameterNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RedeclareExceptionParameterNegative.java
 */

class RedeclareExceptionParameterNegative {
    void m() {
        try {
            throw new RuntimeException();
        } catch (RuntimeException e) {
            int e = 1;   // error: variable e is already defined
        }
    }
}
