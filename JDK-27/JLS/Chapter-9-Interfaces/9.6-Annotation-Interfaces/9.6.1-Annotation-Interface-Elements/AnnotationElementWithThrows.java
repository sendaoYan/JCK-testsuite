/*
 * @test
 * @summary JLS 9.6.1: by virtue of the grammar, a method declaration in an
 *          annotation interface cannot have a throws clause.
 * @compile/fail/ref=AnnotationElementWithThrows.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementWithThrows.java
 */

@interface AnnotationElementWithThrows {
    int value() throws Exception;
}
