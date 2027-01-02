/*
 * @test
 * @summary JLS 14.11.1: a guarded case label with a case pattern is dominated
 *          by a preceding unguarded case label with the same pattern.
 * @compile/fail/ref=GuardedDominatedBySamePatternFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GuardedDominatedBySamePatternFail.java
 */

class GuardedDominatedBySamePatternFail {
    void m(String str) {
        switch (str) {
            case String s -> { }
            case String s when s.length() == 2 -> { }
        }
    }
}
