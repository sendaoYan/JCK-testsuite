/*
 * @test
 * @summary JLS 14.17: the type of the Expression of a return statement must be
 *          assignment compatible with the declared return type of the method.
 * @compile/fail/ref=ReturnTypeIncompatibleFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReturnTypeIncompatibleFail.java
 */

class ReturnTypeIncompatibleFail {
    int m() {
        return "x";
    }
}
