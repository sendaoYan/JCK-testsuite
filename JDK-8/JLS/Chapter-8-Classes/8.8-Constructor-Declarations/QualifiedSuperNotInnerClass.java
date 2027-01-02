/*
 * @test
 * @summary JLS 8.8.7.1 (Java SE 8): a qualified superclass constructor invocation
 *          is a compile-time error if the direct superclass S is not an inner class.
 * @compile/fail/ref=QualifiedSuperNotInnerClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedSuperNotInnerClass.java
 */

class QualifiedSuperBase {}

class QualifiedSuperNotInnerClass extends QualifiedSuperBase {
    QualifiedSuperNotInnerClass(QualifiedSuperBase x) {
        x.super();   // error: qualified super not allowed, S is not an inner class
    }
}
