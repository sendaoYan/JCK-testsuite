/*
 * @test
 * @summary JLS 18.2.1: nested generic inference lifts the nested bounds and
 *          rejects an incompatible target type for the diamond expression.
 * @compile/fail/ref=NestedPolyExpressionIncompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NestedPolyExpressionIncompatible.java
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class NestedPolyExpressionIncompatible {
    List<String> ls = new ArrayList<>(Collections.<Integer>emptyList());
}
