/*
 * @test
 * @summary JLS 5.3/5.1.9 (Java SE 8): if, after the invocation-context
 *          conversions, the argument type is a raw type, an unchecked
 *          conversion may be applied and causes a compile-time unchecked
 *          warning (an error with -Xlint:unchecked -Werror).
 * @compile/fail/ref=InvocationRawArgWarning.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US -Xlint:unchecked -Werror InvocationRawArgWarning.java
 */

import java.util.ArrayList;
import java.util.List;

class InvocationRawArgWarning {
    static void take(List<String> l) { }

    void m() {
        List raw = new ArrayList();
        take(raw);   // unchecked method invocation: raw List to List<String>
    }
}
