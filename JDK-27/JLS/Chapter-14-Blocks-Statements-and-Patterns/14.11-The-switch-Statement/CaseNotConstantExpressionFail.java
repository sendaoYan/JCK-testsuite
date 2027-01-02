/*
 * @test
 * @summary JLS 14.11.1: every case constant must be a constant expression or
 *          the name of an enum constant.
 * @compile/fail/ref=CaseNotConstantExpressionFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CaseNotConstantExpressionFail.java
 */

class CaseNotConstantExpressionFail {
    void m(int i, int k) {
        switch (i) {
            case k:
                break;
        }
    }
}
