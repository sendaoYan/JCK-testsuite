/*
 * @test
 * @summary JLS 14.11.1: no more than one default label may be associated with a
 *          switch block.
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
