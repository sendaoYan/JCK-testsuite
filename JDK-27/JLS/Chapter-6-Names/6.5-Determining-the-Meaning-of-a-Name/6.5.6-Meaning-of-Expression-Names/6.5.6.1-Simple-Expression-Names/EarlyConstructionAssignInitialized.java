/*
 * @test
 * @summary JLS 6.5.6.1 (Java SE 27): in an early construction context, a simple
 *          assignment to an instance variable whose declaration has an
 *          initializer is a compile-time error.
 * @compile/fail/ref=EarlyConstructionAssignInitialized.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US EarlyConstructionAssignInitialized.java
 */

class EarlyConstructionAssignInitialized {
    int x = 0;

    EarlyConstructionAssignInitialized() {
        x = 1;   // error: cannot assign x before super() when it has an initializer
        super();
    }
}
