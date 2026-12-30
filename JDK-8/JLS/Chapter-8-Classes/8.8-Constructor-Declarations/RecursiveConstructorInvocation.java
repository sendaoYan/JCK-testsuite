/*
 * @test
 * @summary JLS 8.8.7.1 (Java SE 8): it is a compile-time error if a constructor
 *          invokes itself directly or indirectly through a cycle of this(...)
 *          invocations.
 * @compile/fail/ref=RecursiveConstructorInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RecursiveConstructorInvocation.java
 */

class RecursiveConstructorInvocation {
    RecursiveConstructorInvocation() {
        this();   // error: recursive constructor invocation
    }
}
