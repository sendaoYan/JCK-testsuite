/*
 * @test
 * @summary JLS 6.5.6.1 (Java SE 27): an instance variable may not be referred to
 *          by a simple expression name in an early construction context of its
 *          class (statements before an explicit constructor invocation).
 * @compile/fail/ref=EarlyConstructionReadField.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EarlyConstructionReadField.java
 */

class EarlyConstructionReadField {
    int x;

    EarlyConstructionReadField() {
        int y = x;   // error: cannot read x before super() is called
        super();
    }
}
