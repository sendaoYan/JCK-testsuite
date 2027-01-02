/*
 * @test
 * @summary JLS 9.9 (Example 9.9-2): a generic function type cannot be
 *          implemented by a lambda expression because there is no syntax for
 *          generic lambdas.
 * @compile/fail/ref=FunctionTypeGenericLambdaNotAllowed.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionTypeGenericLambdaNotAllowed.java
 */

interface G1 {
    <E extends Exception> Object m() throws E;
}

interface G2 {
    <F extends Exception> String m() throws Exception;
}

interface G extends G1, G2 {}

class FunctionTypeGenericLambdaNotAllowed {
    G g = () -> "x";   // error: generic lambda target not allowed
}
