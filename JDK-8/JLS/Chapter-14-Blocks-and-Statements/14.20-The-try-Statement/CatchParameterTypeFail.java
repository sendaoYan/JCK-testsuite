/*
 * @test
 * @summary JLS 14.20 (Java SE 8): each class type used in the denotation of an
 *          exception parameter must be Throwable or a subclass of Throwable;
 *          a catch parameter of type String is a compile-time error.
 * @compile/fail/ref=CatchParameterTypeFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchParameterTypeFail.java
 */

class CatchParameterTypeFail {
    void m() {
        try {
        } catch (String s) {   // error: String is not a Throwable
        }
    }
}
