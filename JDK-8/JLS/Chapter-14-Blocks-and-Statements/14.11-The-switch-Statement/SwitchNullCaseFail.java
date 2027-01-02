/*
 * @test
 * @summary JLS 14.11 (Java SE 8): a case label must be a constant expression;
 *          null is not a constant expression, so case null is a compile-time
 *          error.
 * @compile/fail/ref=SwitchNullCaseFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SwitchNullCaseFail.java
 */

class SwitchNullCaseFail {
    void m(String s) {
        switch (s) {
            case null: break;   // error: constant expression required
        }
    }
}
