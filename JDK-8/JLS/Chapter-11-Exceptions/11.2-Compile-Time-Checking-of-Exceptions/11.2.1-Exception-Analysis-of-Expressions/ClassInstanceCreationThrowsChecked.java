/*
 * @test
 * @summary JLS 11.2.1 (Java SE 8): a class instance creation expression can throw
 *          the checked exception classes of the chosen constructor's throws clause.
 * @compile/fail/ref=ClassInstanceCreationThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassInstanceCreationThrowsChecked.java
 */

import java.io.IOException;

class ClassInstanceCreationThrowsChecked {
    void m() {
        new C();   // error: unreported exception IOException from constructor C()
    }

    static class C {
        C() throws IOException {}
    }
}
