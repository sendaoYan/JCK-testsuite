/*
 * @test
 * @summary JLS 4.7: X<?>.Y<Object> is not reifiable because Y<Object> is not
 *          reifiable; it cannot be the element type in an array creation
 *          expression.
 * @compile/fail/ref=NestedNonReifiableArrayCreation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NestedNonReifiableArrayCreation.java
 */

class X<T> {
    class Y<U> {}
}

class NestedNonReifiableArrayCreation {
    void m() {
        X<?>.Y<Object>[] a = new X<?>.Y<Object>[1];
    }
}
