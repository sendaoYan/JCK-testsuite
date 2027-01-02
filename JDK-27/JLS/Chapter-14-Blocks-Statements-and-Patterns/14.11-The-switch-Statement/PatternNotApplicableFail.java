/*
 * @test
 * @summary JLS 14.11.1: every pattern associated with a switch block must be
 *          applicable at the type of the selector expression.
 * @compile/fail/ref=PatternNotApplicableFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PatternNotApplicableFail.java
 */

class PatternNotApplicableFail {
    void m(String s) {
        switch (s) {
            case Integer i -> { }
            default -> { }
        }
    }
}
