/*
 * @test
 * @summary JLS 15.29: ++ is not among the operators of a constant expression,
 *          so x++ is not a constant expression and cannot be a case label.
 * @compile/fail/ref=CaseIncrementExpression.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CaseIncrementExpression.java
 */

class CaseIncrementExpression {
    void m(int x) {
        switch (x) {
            case x++: break;
        }
    }
}
