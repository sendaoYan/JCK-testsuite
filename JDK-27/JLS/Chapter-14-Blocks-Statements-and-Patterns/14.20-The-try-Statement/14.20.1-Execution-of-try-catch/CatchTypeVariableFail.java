/*
 * @test
 * @summary JLS 14.20: it is a compile-time error if a type variable is used in
 *          the type of an exception parameter.
 * @compile/fail/ref=CatchTypeVariableFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchTypeVariableFail.java
 */

class CatchTypeVariableFail {
    <T extends Throwable> void m(T t) {
        try {
        } catch (T e) {
        }
    }
}
