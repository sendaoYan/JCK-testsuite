/*
 * @test
 * @summary JLS 14.22: a catch block for a checked exception type is
 *          unreachable if nothing in the try block can throw a checked
 *          exception assignment compatible with that type.
 * @compile/fail/ref=UnreachableCatchNeverThrownFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableCatchNeverThrownFail.java
 */

import java.io.IOException;

class UnreachableCatchNeverThrownFail {
    void m() {
        try {
        } catch (IOException e) {
        }
    }
}
