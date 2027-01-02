/*
 * @test
 * @summary JLS 9.6.4.7: SafeVarargs prevents the compiler from reporting
 *          unchecked warnings at invocation expressions of a variable arity
 *          method whose variable arity parameter has a non-reifiable element
 *          type; the same invocation without SafeVarargs still warns.
 * @compile/ref=SafeVarargsInvocationSuppression.out -XDrawDiagnostics -Xlint:unchecked -J-Duser.language=en -J-Duser.country=US SafeVarargsInvocationSuppression.java
 */

import java.util.Arrays;
import java.util.List;

class SafeVarargsInvocationSuppression {
    @SafeVarargs
    static <T> List<T> safe(T... elements) {
        return Arrays.asList(elements);
    }

    static <T> List<T> unsafe(T... elements) {
        return Arrays.asList(elements);
    }

    void use(List<String> l) {
        safe(l);     // no warning: @SafeVarargs suppresses it
        unsafe(l);   // warning: unchecked generic array creation for varargs parameter
    }
}
