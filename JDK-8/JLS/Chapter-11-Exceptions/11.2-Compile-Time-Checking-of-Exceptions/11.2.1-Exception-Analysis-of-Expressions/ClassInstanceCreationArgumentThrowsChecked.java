/*
 * @test
 * @summary JLS 11.2.1 (Java SE 8): a class instance creation expression can
 *          throw an exception class if some expression of the argument list can
 *          throw it.
 * @compile/fail/ref=ClassInstanceCreationArgumentThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassInstanceCreationArgumentThrowsChecked.java
 */

import java.io.IOException;

class ClassInstanceCreationArgumentThrowsChecked {
    void m() {
        new C(f());   // error: unreported IOException from argument expression f()
    }

    static class C {
        C(Helper h) {}
    }

    Helper f() throws IOException { return null; }

    static class Helper {}
}
