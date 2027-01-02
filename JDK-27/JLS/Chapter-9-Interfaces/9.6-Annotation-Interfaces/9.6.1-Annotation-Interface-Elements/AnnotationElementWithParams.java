/*
 * @test
 * @summary JLS 9.6.1: by virtue of the grammar, a method declaration in an
 *          annotation interface cannot have formal parameters.
 * @compile/fail/ref=AnnotationElementWithParams.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementWithParams.java
 */

@interface AnnotationElementWithParams {
    int value(int x);
}
