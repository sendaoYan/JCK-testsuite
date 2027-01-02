/*
 * @test
 * @summary JLS 14.11.1: a default label may not precede a case label with a
 *          null literal.
 * @compile/fail/ref=DefaultBeforeNullFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DefaultBeforeNullFail.java
 */

class DefaultBeforeNullFail {
    void m(Object o) {
        switch (o) {
            default -> { }
            case null -> { }
        }
    }
}
