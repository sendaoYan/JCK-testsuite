/*
 * @test
 * @summary JLS 15.27.2 (m8) (Java SE 8): a local variable used but not declared
 *          in a lambda body must be definitely assigned before the lambda body.
 *          Here y is assigned only inside the lambda and is not definitely
 *          assigned before it; javac 8 rejects the capture (diagnosed as a
 *          non-effectively-final variable reference).
 * @compile/fail/ref=LambdaAssignedNotDefinitelyAssigned.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaAssignedNotDefinitelyAssigned.java
 */

class LambdaAssignedNotDefinitelyAssigned {
    static void foo(Runnable r) { }

    void m8() {
        int y;
        foo(() -> y = 1);
    }
}
