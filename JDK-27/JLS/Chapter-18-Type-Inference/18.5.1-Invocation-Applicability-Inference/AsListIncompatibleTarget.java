/*
 * @test
 * @summary JLS 18.5.2.1: invocation type inference for Arrays.asList(1, 2.0)
 *          cannot satisfy the equality bound alpha = Integer together with the
 *          lower bounds Integer <: alpha and Double <: alpha.
 * @compile/fail/ref=AsListIncompatibleTarget.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AsListIncompatibleTarget.java
 */

import java.util.Arrays;
import java.util.List;

class AsListIncompatibleTarget {
    List<Integer> li = Arrays.asList(1, 2.0);
}
