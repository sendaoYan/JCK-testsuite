/*
 * @test
 * @summary JLS 14.11.1.1: IPair(A,A), IPair(B,B), IPair(C,C) do not rewrite to
 *          IPair(I,I) because the components are not combined on the same
 *          values; the switch block is not exhaustive.
 * @compile/fail/ref=NonExhaustiveRecordRewriteIPairFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NonExhaustiveRecordRewriteIPairFail.java
 */

sealed interface I permits A, B, C { }
final class A implements I { }
final class B implements I { }
record C(int j) implements I { }
record IPair(I i, I j) { }

class NonExhaustiveRecordRewriteIPairFail {
    static int f(IPair p) {
        return switch (p) {
            case IPair(A a, A a2) -> 0;
            case IPair(B b, B b2) -> 1;
            case IPair(C c, C c2) -> 2;
        };
    }
}
