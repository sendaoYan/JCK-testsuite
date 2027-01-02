/*
 * @test
 * @summary JLS 5.1.10: capture conversion is not applied recursively. The
 *          result of List<List<?>>.get(0) is List<?> (its type argument is not
 *          captured further), so it is not assignable to List<String>.
 * @compile/fail/ref=CaptureNotRecursiveNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CaptureNotRecursiveNegative.java
 */

import java.util.List;

class CaptureNotRecursiveNegative {
    void m(List<List<?>> ll) {
        List<String> s = ll.get(0);   // error: List<capture of ?> is not List<String>
    }
}
