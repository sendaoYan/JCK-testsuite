/*
 * @test
 * @summary JLS 8.8.7.1: if the direct superclass S is an inner member class, an
 *          unqualified superclass constructor invocation is a compile-time error
 *          when S is not a member of a class enclosing C.
 * @compile/fail/ref=SuperInvocationEnclosingInstanceRequired.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperInvocationEnclosingInstanceRequired.java
 */
class Outer {
    class Inner {}
}

class Child extends Outer.Inner {
    Child() {
        super();   // error: an enclosing instance that contains Outer.Inner is required
    }
}
