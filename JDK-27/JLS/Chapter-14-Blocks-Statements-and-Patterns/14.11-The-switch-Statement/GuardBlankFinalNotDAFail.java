/*
 * @test
 * @summary JLS 14.11.1: a blank final variable used in a guard must be
 *          definitely assigned before the guard.
 * @compile/fail/ref=GuardBlankFinalNotDAFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GuardBlankFinalNotDAFail.java
 */

class GuardBlankFinalNotDAFail {
    void m(Object o, boolean flag) {
        final boolean b;
        if (flag) b = true;
        switch (o) {
            case Integer i when b -> { }
            default -> { }
        }
    }
}
