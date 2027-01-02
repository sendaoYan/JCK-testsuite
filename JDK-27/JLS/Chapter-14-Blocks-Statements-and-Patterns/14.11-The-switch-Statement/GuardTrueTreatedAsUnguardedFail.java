/*
 * @test
 * @summary JLS 14.11.1: a case label with a guard that is the constant true is
 *          unguarded, so a later unguarded label with the same pattern is
 *          dominated.
 * @compile/fail/ref=GuardTrueTreatedAsUnguardedFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GuardTrueTreatedAsUnguardedFail.java
 */

class GuardTrueTreatedAsUnguardedFail {
    void m(Integer j) {
        switch (j) {
            case Integer i when true -> { }
            case Integer k -> { }
        }
    }
}
