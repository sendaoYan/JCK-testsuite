/*
 * @test
 * @summary JLS 14.7: it is a compile-time error if the name of a label is used
 *          in another labeled statement contained within its scope.
 * @compile/fail/ref=LabelAlreadyInUseFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LabelAlreadyInUseFail.java
 */

class LabelAlreadyInUseFail {
    void m() {
        l: { l: { } }
    }
}
