/*
 * @test
 * @summary JLS 9.6.1: it is a compile-time error if a method declared in an
 *          annotation interface has a signature override-equivalent to that of
 *          a public or protected method declared in Object or in Annotation.
 * @compile/fail/ref=AnnotationElementObjectMethodClash.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementObjectMethodClash.java
 */

@interface AnnotationElementObjectMethodClash {
    int hashCode();
}
