/*
 * @test
 * @summary JLS 14.7 (Java SE 8): it is a compile-time error if the name of a
 *          label of a labeled statement is used within the scope of the label
 *          as a label of another labeled statement; the scope of a label is
 *          the immediately contained Statement.
 * @compile/fail/ref=LabelAlreadyInUseFail.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US LabelAlreadyInUseFail.java
 */

class LabelAlreadyInUseFail {
    void m() {
        l: {        // scope of l is the block { l: { } }
            l: {    // error: label l already in use
            }
        }
    }
}
