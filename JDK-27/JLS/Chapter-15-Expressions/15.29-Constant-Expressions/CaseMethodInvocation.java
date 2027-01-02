/*
 * @test
 * @summary JLS 15.29: a method invocation is not among the forms of a
 *          constant expression, so Math.abs(1) cannot be a case label.
 * @compile/fail/ref=CaseMethodInvocation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US CaseMethodInvocation.java
 */

class CaseMethodInvocation {
    void m(int x) {
        switch (x) {
            case Math.abs(1): break;
        }
    }
}
