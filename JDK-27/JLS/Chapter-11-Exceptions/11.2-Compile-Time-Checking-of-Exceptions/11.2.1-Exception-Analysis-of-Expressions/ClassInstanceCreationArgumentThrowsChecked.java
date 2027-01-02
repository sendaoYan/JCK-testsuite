/*
 * @test
 * @summary JLS 11.2.1: a class instance creation expression can throw an
 *          exception class E that some expression of its argument list can
 *          throw.
 * @compile/fail/ref=ClassInstanceCreationArgumentThrowsChecked.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassInstanceCreationArgumentThrowsChecked.java
 */

import java.io.IOException;

class ClassInstanceCreationArgumentThrowsChecked {
    void m() {
        new C(f());   // error: unreported IOException thrown by argument expression f()
    }

    static class C {
        C(int x) {}
    }

    int f() throws IOException { return 1; }
}
