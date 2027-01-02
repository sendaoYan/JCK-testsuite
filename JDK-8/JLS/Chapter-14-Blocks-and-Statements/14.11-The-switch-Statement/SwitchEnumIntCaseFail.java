/*
 * @test
 * @summary JLS 14.11 (Java SE 8): for a switch over an enum type, every case
 *          label must be the unqualified name of an enumeration constant of
 *          that type; an int case label is a compile-time error.
 * @compile/fail/ref=SwitchEnumIntCaseFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchEnumIntCaseFail.java
 */

enum SwitchEnumIntCaseEnum { A }

class SwitchEnumIntCaseFail {
    void m(SwitchEnumIntCaseEnum e) {
        switch (e) {
            case 1: break;   // error: enum switch case label must be an unqualified enum constant
        }
    }
}
