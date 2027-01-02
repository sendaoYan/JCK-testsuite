/*
 * @test
 * @summary JLS 9.1.1.3: the static modifier is permitted on a member interface
 *          but not on a local interface.
 * @compile/fail/ref=LocalInterfaceCannotBeStatic.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LocalInterfaceCannotBeStatic.java
 */

class LocalInterfaceCannotBeStatic {
    void m() {
        static interface L {}   // error: static not permitted on a local interface
    }
}
