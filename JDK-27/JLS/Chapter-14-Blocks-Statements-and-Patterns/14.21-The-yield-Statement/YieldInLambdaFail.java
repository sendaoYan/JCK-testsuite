/*
 * @test
 * @summary JLS 14.21: it is a compile-time error if the yield target contains
 *          a lambda expression that encloses the yield statement.
 * @compile/fail/ref=YieldInLambdaFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US YieldInLambdaFail.java
 */

class YieldInLambdaFail {
    void m(int x) {
        switch (x) {
            default -> {
                Runnable r = () -> { yield 1; };
            }
        }
    }
}
