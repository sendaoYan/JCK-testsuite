/*
 * @test
 * @summary JLS 14.11.1: a case null, default label is dominated by a preceding
 *          unguarded case pattern that is unconditional for the selector type.
 * @compile/fail/ref=CaseNullDefaultDominatedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CaseNullDefaultDominatedFail.java
 */

class CaseNullDefaultDominatedFail {
    void m(Object o) {
        switch (o) {
            case Object obj -> { }
            case null, default -> { }
        }
    }
}
