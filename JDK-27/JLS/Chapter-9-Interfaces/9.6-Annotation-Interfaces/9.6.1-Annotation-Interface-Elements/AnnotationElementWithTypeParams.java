/*
 * @test
 * @summary JLS 9.6.1: by virtue of the grammar, a method declaration in an
 *          annotation interface cannot have type parameters.
 * @compile/fail/ref=AnnotationElementWithTypeParams.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementWithTypeParams.java
 */

@interface AnnotationElementWithTypeParams {
    <T> int value();
}
