/*
 * @test
 * @summary JLS 4.6 (Java SE 8): the erasure of a method signature replaces
 *          formal parameter types by their erasures; m(List<String>) and
 *          m(List<Integer>) have the same erased signature and cannot
 *          coexist in one class.
 * @compile/fail/ref=MethodSignatureErasureClash.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodSignatureErasureClash.java
 */

import java.util.List;

class MethodSignatureErasureClash {
    void m(List<String> l) {}
    void m(List<Integer> l) {}
}
