/*
 * @test
 * @summary JLS 15.12.2 (Java SE 8): Example 15.12.2-1 - a member method is
 *          potentially applicable only if it is accessible; for
 *          Doubler.two(3) the only applicable method is private, so the
 *          method invocation is a compile-time error.
 * @compile/fail/ref=InaccessibleApplicableMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InaccessibleApplicableMethod.java
 */

class Doubler {
    static int two() { return two(1); }
    private static int two(int i) { return 2 * i; }
}

class InaccessibleApplicableMethod extends Doubler {
    static long two(long j) { return j + j; }

    void m() {
        Doubler.two(3);   // error: two(int) has private access in Doubler
    }
}
