/*
 * @test
 * @summary JLS 4.10.4: lub(List<String>, List<String>) is List<String> (k = 1
 *          gives the type itself), so the conditional expression is not
 *          assignable to List<Object>. Compile-time error.
 * @compile/fail/ref=LeastUpperBoundBadAssignment.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LeastUpperBoundBadAssignment.java
 */

import java.util.List;
import java.util.ArrayList;

public class LeastUpperBoundBadAssignment {
    void m() {
        List<String> ls = new ArrayList<String>();
        List<Object> bad = true ? ls : ls;
    }
}
