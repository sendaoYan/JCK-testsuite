/*
 * @test
 * @summary JLS 15.9.2/8.8.7: unqualified creation of an inner member class in
 *          the early construction context of its enclosing class (before the
 *          explicit constructor invocation) is a compile-time error.
 * @compile/fail/ref=EarlyConstructionContextInnerCreation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EarlyConstructionContextInnerCreation.java
 */

class EarlyConstructionContextInnerCreation {
    int x;
    class Inner { }
    EarlyConstructionContextInnerCreation() {
        Object o = new Inner();
        super();
    }
}
