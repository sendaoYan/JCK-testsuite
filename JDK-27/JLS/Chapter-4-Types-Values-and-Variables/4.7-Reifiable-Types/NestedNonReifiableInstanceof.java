/*
 * @test
 * @summary JLS 4.7: X<?>.Y<Object> is not reifiable; it may not be the type
 *          that follows the instanceof operator.
 * @compile/fail/ref=NestedNonReifiableInstanceof.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NestedNonReifiableInstanceof.java
 */

class X<T> {
    class Y<U> {}
}

class NestedNonReifiableInstanceof {
    boolean m(Object o) {
        return o instanceof X<?>.Y<Object>;
    }
}
