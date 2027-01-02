/*
 * @test
 * @summary JLS 8.8.7.1 (Java SE 8): in a qualified superclass constructor
 *          invocation, the type of the qualifying expression p must be the
 *          immediately enclosing class O of S or a subclass of O.
 * @compile/fail/ref=QualifiedSuperWrongQualifierType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedSuperWrongQualifierType.java
 */

class QualifierBase {}

class QualifierEnclosing extends QualifierBase {
    class Inner {}
}

class QualifiedSuperWrongQualifierType extends QualifierEnclosing.Inner {
    QualifiedSuperWrongQualifierType(QualifierBase x) {
        x.super();   // error: QualifierBase is not QualifierEnclosing or a subclass
    }
}
