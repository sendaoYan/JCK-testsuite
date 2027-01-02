/*
 * @test
 * @summary JLS 15.27.3 (contrast with 15.13.2): a lambda expression is
 *          congruent with a function type only if the function type has no
 *          type parameters; unlike a method reference, a lambda cannot be
 *          congruent with a generic function type.
 * @compile/fail/ref=LambdaForGenericFunctionType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaForGenericFunctionType.java
 */

import java.util.ArrayList;
import java.util.List;

interface ListFactory {
    <T> List<T> make();
}

class LambdaForGenericFunctionType {
    ListFactory lf = () -> new ArrayList<>();
}
