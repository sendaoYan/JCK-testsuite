/*
 * @test
 * @summary JLS 4.12.2 (Java SE 8): a compile-time unchecked warning is given
 *          at the declaration of a variable arity method with a non-reifiable
 *          element type (possible heap pollution) and at any invocation of
 *          the method (unchecked generic array creation for the varargs
 *          parameter); the unsafe aliasing assignment array[0] = tmpList
 *          itself gets no warning.
 * @compile/fail/ref=VarargsHeapPollutionWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror VarargsHeapPollutionWarning.java
 */

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class VarargsHeapPollutionWarning {
    static void m(List<String>... stringLists) {
        Object[] array = stringLists;
        List<Integer> tmpList = Arrays.asList(42);
        array[0] = tmpList;
        String s = stringLists[0].get(0);
    }

    void call() {
        m(new ArrayList<String>());
    }
}
