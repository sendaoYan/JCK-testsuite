/*
 * @test
 * @summary JLS 15.12.2.1 (Example 15.12.2-1): a method is potentially
 *          applicable only if it is a member of the type to search and is
 *          accessible; a private static method of a superclass is not
 *          accessible from a subclass, so the invocation is a compile-time
 *          error.
 * @compile/fail/ref=PrivateStaticMethodNotApplicable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PrivateStaticMethodNotApplicable.java
 */

class Doubler {
    private static int two(int i) { return 2 * i; }
}

class PrivateStaticMethodNotApplicable extends Doubler {
    void test() {
        Doubler.two(3);
    }
}
