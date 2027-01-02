/*
 * @test
 * @summary JLS 4.11: an exception parameter declaration disallows a
 *          parameterized reference type; catch (ArrayList<String> e) is a
 *          compile-time error.
 * @compile/fail/ref=ParameterizedExceptionParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ParameterizedExceptionParameter.java
 */

import java.util.ArrayList;

class ParameterizedExceptionParameter {
    void m() {
        try {
            throw new RuntimeException();
        } catch (ArrayList<String> e) {
        }
    }
}
