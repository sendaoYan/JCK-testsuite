/*
 * @test
 * @summary JLS 8.8.1: the formal parameters of a constructor follow the rules of
 *          method formal parameters, including uniqueness of parameter names.
 * @compile/fail/ref=DuplicateConstructorParameterName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DuplicateConstructorParameterName.java
 */

class DuplicateConstructorParameterName {
    DuplicateConstructorParameterName(int x, int x) {}   // error: duplicate parameter
}
