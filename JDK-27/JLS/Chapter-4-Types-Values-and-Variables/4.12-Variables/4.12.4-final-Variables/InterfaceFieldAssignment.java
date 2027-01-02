/*
 * @test
 * @summary JLS 4.12.4: a field of an interface is implicitly final, so
 *          assigning to it is a compile-time error.
 * @compile/fail/ref=InterfaceFieldAssignment.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InterfaceFieldAssignment.java
 */

interface Constants {
    int CONST = 1;
}

public class InterfaceFieldAssignment {
    void m() {
        Constants.CONST = 2;
    }
}
