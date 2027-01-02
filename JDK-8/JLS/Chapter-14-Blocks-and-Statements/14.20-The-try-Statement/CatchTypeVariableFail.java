/*
 * @test
 * @summary JLS 14.20 (Java SE 8): it is a compile-time error if a type variable
 *          is used in the denotation of the type of an exception parameter.
 * @compile/fail/ref=CatchTypeVariableFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchTypeVariableFail.java
 */

class CatchTypeVariableFail {
    <T extends Exception> void m() {
        try {
        } catch (T t) {   // error: type variable may not be a catch parameter type
        }
    }
}
