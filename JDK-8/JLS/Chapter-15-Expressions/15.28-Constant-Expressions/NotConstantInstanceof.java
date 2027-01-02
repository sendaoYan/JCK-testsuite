/*
 * @test
 * @summary JLS 15.28 (Java SE 8): instanceof is not an allowed operator in a
 *          constant expression, so an expression using it cannot be a case
 *          label.
 * @compile/fail/ref=NotConstantInstanceof.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NotConstantInstanceof.java
 */

class NotConstantInstanceof {
    void m(Object o) {
        switch (1) {
            case (o instanceof String ? 1 : 2): break;   // error: constant expression required
        }
    }
}
