/*
 * @test
 * @summary JLS 14.11 (Java SE 8): no two case constants associated with a
 *          switch block may have the same value; the char constant 'a' and the
 *          int constant 97 denote the same value, so using both is a
 *          compile-time error.
 * @compile/fail/ref=SwitchDuplicateCharIntCaseFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchDuplicateCharIntCaseFail.java
 */

class SwitchDuplicateCharIntCaseFail {
    void m(int v) {
        switch (v) {
            case 'a': break;
            case 97: break;   // error: duplicate case label ('a' == 97)
        }
    }
}
