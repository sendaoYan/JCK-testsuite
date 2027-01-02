/*
 * @test
 * @summary JLS 8.8.7.1: a qualified superclass constructor invocation is a
 *          compile-time error if the direct superclass S is not an inner class.
 * @compile/fail/ref=QualifiedSuperNonInnerClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedSuperNonInnerClass.java
 */
class QualifiedSuperBase {}

class QualifiedSuperNonInnerClass extends QualifiedSuperBase {
    QualifiedSuperNonInnerClass(QualifiedSuperBase x) {
        x.super();   // error: qualified super not allowed, S is not an inner class
    }
}
