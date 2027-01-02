/*
 * @test
 * @summary JLS 8.8.7 (Java SE 8): it is a compile-time error for a constructor to
 *          invoke itself indirectly through a cycle of this(...) invocations.
 *          The diagnostic's source position drifts across JDK builds (8u502
 *          reports line 10, 8.0.512 line 9), so assert only the rejection.
 * @compile/fail IndirectRecursiveConstructorInvocation.java
 */

class IndirectRecursiveConstructorInvocation {
    IndirectRecursiveConstructorInvocation() { this(1); }
    IndirectRecursiveConstructorInvocation(int q) { this(); }   // cycle
}
