/*
 * @test
 * @summary JLS 14.11.1: a case null, default label may not be followed by any
 *          other switch label.
 * @compile/fail/ref=CaseNullDefaultNotLastFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CaseNullDefaultNotLastFail.java
 */

class CaseNullDefaultNotLastFail {
    void m(String s) {
        switch (s) {
            case null, default -> { }
            case "x" -> { }
        }
    }
}
