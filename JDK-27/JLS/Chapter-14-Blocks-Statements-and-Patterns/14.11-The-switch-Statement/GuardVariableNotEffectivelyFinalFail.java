/*
 * @test
 * @summary JLS 14.11.1: a local variable or parameter referenced by a guard but
 *          not declared in the guard must be final or effectively final.
 * @compile/fail/ref=GuardVariableNotEffectivelyFinalFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GuardVariableNotEffectivelyFinalFail.java
 */

class GuardVariableNotEffectivelyFinalFail {
    void m(Object o, int k) {
        k++;
        switch (o) {
            case Integer i when i == k -> { }
            default -> { }
        }
    }
}
