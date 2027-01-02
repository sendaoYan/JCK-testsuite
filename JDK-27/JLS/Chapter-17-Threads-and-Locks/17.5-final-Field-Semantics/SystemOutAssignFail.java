/*
 * @test
 * @summary JLS 17.5.4: System.out is a write-protected static final field and
 *          may not be assigned by user code; only System.setOut can change it.
 * @compile/fail/ref=SystemOutAssignFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SystemOutAssignFail.java
 */

class SystemOutAssignFail {
    void m() {
        System.out = null;   // error: cannot assign a value to static final field out
    }
}
