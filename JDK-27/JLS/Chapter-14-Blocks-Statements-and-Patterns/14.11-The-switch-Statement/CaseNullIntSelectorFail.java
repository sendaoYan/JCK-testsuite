/*
 * @test
 * @summary JLS 14.11.1: if a null literal is associated with a switch block,
 *          the selector type must be a reference type (or the null type); an
 *          int selector cannot be switch compatible with a case null label.
 * @compile/fail/ref=CaseNullIntSelectorFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CaseNullIntSelectorFail.java
 */

class CaseNullIntSelectorFail {
    void m(int i) {
        switch (i) {
            case null -> { }
            default -> { }
        }
    }
}
