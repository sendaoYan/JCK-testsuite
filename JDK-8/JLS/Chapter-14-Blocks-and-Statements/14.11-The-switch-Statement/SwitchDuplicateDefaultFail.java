/*
 * @test
 * @summary JLS 14.11 (Java SE 8): a switch block may have at most one default
 *          label; a second default label is a compile-time error.
 * @compile/fail/ref=SwitchDuplicateDefaultFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchDuplicateDefaultFail.java
 */

class SwitchDuplicateDefaultFail {
    void m(int v) {
        switch (v) {
            default: break;
            default: break;   // error: duplicate default label
        }
    }
}
