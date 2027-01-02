/*
 * @test
 * @summary JLS 14.22: a yield statement cannot complete normally, so a
 *          following statement in the same block is unreachable.
 * @compile/fail/ref=UnreachableAfterYieldFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnreachableAfterYieldFail.java
 */

class UnreachableAfterYieldFail {
    int m(int x) {
        return switch (x) {
            default -> {
                yield 1;
                int z = 2;
            }
        };
    }
}
