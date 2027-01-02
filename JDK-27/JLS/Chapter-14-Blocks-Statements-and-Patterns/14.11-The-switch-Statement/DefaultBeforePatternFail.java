/*
 * @test
 * @summary JLS 14.11.1: a default label may not precede a case label with case
 *          patterns.
 * @compile/fail/ref=DefaultBeforePatternFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DefaultBeforePatternFail.java
 */

class DefaultBeforePatternFail {
    void m(Object o) {
        switch (o) {
            default -> { }
            case String s -> { }
        }
    }
}
