/*
 * @test
 * @summary JLS 15.20.2 (Example 15.20.2-1 Test2): the RelationalExpression
 *          must be cast-compatible with the ReferenceType; List<Integer> is
 *          not castable to ArrayList<String>, so instanceof is a compile-time
 *          error.
 * @compile/fail/ref=InstanceofIncompatibleParameterized.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceofIncompatibleParameterized.java
 */

import java.util.ArrayList;
import java.util.List;

class InstanceofIncompatibleParameterized {
    boolean m(List<Integer> x) { return x instanceof ArrayList<String>; }
}
