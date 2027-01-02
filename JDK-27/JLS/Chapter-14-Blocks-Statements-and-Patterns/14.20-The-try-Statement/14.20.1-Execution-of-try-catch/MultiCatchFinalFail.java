/*
 * @test
 * @summary JLS 14.20: an exception parameter of a multi-catch clause is
 *          implicitly declared final, so it cannot be assigned.
 * @compile/fail/ref=MultiCatchFinalFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MultiCatchFinalFail.java
 */

import java.io.FileNotFoundException;

class MultiCatchFinalFail {
    // Declares both alternatives so the catch clause is reachable: the only
    // diagnostic is the assignment to the implicitly final parameter.
    void mayThrow() throws FileNotFoundException, IllegalAccessException { }

    void m() {
        try {
            mayThrow();
        } catch (FileNotFoundException | IllegalAccessException e) {
            e = new FileNotFoundException();   // error: implicitly final
        }
    }
}
