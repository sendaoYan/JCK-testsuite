/*
 * @test
 * @summary JLS 14.20: each class type used in the type of an exception
 *          parameter must be Throwable or a subclass of Throwable.
 * @compile/fail/ref=CatchNonThrowableTypeFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CatchNonThrowableTypeFail.java
 */

class CatchNonThrowableTypeFail {
    void m() {
        try {
        } catch (String e) {
        }
    }
}
