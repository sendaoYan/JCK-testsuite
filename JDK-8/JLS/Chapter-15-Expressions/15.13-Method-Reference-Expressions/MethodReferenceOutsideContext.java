/*
 * @test
 * @summary JLS 15.13 (Java SE 8): "It is a compile-time error if a method
 *          reference expression occurs in a program in someplace other than
 *          an assignment context (§5.2), an invocation context (§5.3), or a
 *          casting context (§5.5)."  An expression statement is none of
 *          these.
 * @compile/fail/ref=MethodReferenceOutsideContext.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceOutsideContext.java
 */

class MethodReferenceOutsideContext {
    void m() {
        String::length;   // error: not a statement
    }
}
