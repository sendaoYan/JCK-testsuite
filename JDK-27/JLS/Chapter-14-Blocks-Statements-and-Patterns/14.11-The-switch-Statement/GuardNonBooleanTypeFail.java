/*
 * @test
 * @summary JLS 14.11.1: a guard associated with a case label must have type
 *          boolean or Boolean.
 * @compile/fail/ref=GuardNonBooleanTypeFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US GuardNonBooleanTypeFail.java
 */

class GuardNonBooleanTypeFail {
    void m(Object o) {
        switch (o) {
            case Integer i when 1 -> { }
            default -> { }
        }
    }
}
