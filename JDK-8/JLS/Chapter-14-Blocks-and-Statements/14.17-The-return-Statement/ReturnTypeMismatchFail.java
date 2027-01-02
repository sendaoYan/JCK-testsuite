/*
 * @test
 * @summary JLS 14.17 (Java SE 8): when a return statement with an Expression
 *          appears in a method declaration, the Expression must be assignable
 *          to the declared return type of the method.
 * @compile/fail/ref=ReturnTypeMismatchFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnTypeMismatchFail.java
 */

class ReturnTypeMismatchFail {
    int r() {
        return "s";   // error: String cannot be converted to int
    }
}
