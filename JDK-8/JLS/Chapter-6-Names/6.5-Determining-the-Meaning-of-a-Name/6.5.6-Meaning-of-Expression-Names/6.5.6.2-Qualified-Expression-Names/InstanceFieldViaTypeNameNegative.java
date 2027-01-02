/*
 * @test
 * @summary JLS 6.5.6.2 (Java SE 8): if Q is a type name and the single
 *          accessible member field named Id is not a class variable (not
 *          declared static), then a compile-time error occurs.
 * @compile/fail/ref=InstanceFieldViaTypeNameNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceFieldViaTypeNameNegative.java
 */

class InstanceFieldViaTypeNameNegative {
    static class Point { int x, y; }

    void m() {
        int v = Point.x;   // error: non-static variable x cannot be referenced from a static context
    }
}
