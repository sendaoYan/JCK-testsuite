/*
 * @test
 * @summary JLS 9.6.4.7: SafeVarargs on a static generic varargs method
 *          suppresses the unchecked heap-pollution warning for its parameterized
 *          vararg type, while the same method without the SafeVarargs
 *          annotation still warns.
 * @compile/ref=SafeVarargsMethod.out -XDrawDiagnostics -Xlint:unchecked -J-Duser.language=en -J-Duser.country=US SafeVarargsMethod.java
 */

import java.util.Arrays;
import java.util.List;

class SafeVarargsMethod {
    @SafeVarargs
    static <T> List<T> listOf(T... elements) {
        return Arrays.asList(elements);
    }
}

class UnsafeVarargsControl {
    static <T> List<T> listOf(T... elements) {
        return Arrays.asList(elements);
    }
}
