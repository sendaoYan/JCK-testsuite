/*
 * @test
 * @summary JLS 14.11.1: a guard cannot be a constant expression with value false.
 * @compile/fail/ref=GuardConstantFalseFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GuardConstantFalseFail.java
 */

class GuardConstantFalseFail {
    void m(Object o) {
        switch (o) {
            case Integer i when false -> { }
            default -> { }
        }
    }
}
