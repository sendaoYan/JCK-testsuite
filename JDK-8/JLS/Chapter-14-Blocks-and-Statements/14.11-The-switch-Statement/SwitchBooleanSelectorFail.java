/*
 * @test
 * @summary JLS 14.11 (Java SE 8): the type of the switch Expression must be an
 *          integral type, String, or an enum type; a boolean selector is a
 *          compile-time error.
 * @compile/fail/ref=SwitchBooleanSelectorFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchBooleanSelectorFail.java
 */

class SwitchBooleanSelectorFail {
    void m() {
        switch (true) {   // error: boolean is not an allowed switch selector type
        }
    }
}
