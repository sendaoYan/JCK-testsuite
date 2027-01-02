/*
 * @test
 * @summary JLS 11.2.3 (Java SE 8): a catch clause for a checked exception E1 is
 *          a compile-time error if the corresponding try block cannot throw a
 *          checked exception class that is a subclass or superclass of E1
 *          (unless E1 is Exception or a superclass of Exception).
 * @compile/fail/ref=CatchNeverThrownCheckedException.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchNeverThrownCheckedException.java
 */

import java.io.IOException;

class CatchNeverThrownCheckedException {
    void m() {
        try {
        } catch (IOException e) {   // error: IOException never thrown in try
        }
    }
}
