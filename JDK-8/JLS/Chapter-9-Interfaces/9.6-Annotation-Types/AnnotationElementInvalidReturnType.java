/*
 * @test
 * @summary JLS 9.6.1 (Java SE 8): an annotation interface element may not have a
 *          return type that is a reference type other than String, Class, an enum,
 *          or an annotation interface.
 * @compile/fail/ref=AnnotationElementInvalidReturnType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementInvalidReturnType.java
 */

@interface AnnotationElementInvalidReturnType {
    java.util.List m();   // error: invalid type for annotation interface element
}
