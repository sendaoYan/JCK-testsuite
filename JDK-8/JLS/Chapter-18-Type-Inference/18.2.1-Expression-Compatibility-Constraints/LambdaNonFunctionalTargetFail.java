/*
 * @test
 * @summary JLS 18.2.1 (Java SE 8): if the target type T of a lambda expression
 *          is not a functional interface type, the constraint reduces to
 *          false; Object is not a functional interface.
 * @compile/fail/ref=LambdaNonFunctionalTargetFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LambdaNonFunctionalTargetFail.java
 */

class LambdaNonFunctionalTargetFail {
    void m() {
        Object o = (String s) -> s;   // error: Object is not a functional interface
    }
}
