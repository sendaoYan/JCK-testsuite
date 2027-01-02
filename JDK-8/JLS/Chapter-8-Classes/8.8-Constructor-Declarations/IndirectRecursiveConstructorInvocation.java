/*
 * @test
 * @summary JLS 8.8.7 (Java SE 8): it is a compile-time error for a constructor to
 *          invoke itself indirectly through a cycle of this(...) invocations.
 * @compile/fail/ref=IndirectRecursiveConstructorInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US IndirectRecursiveConstructorInvocation.java
 */

class IndirectRecursiveConstructorInvocation {
    IndirectRecursiveConstructorInvocation() { this(1); }
    IndirectRecursiveConstructorInvocation(int q) { this(); }   // cycle
}
