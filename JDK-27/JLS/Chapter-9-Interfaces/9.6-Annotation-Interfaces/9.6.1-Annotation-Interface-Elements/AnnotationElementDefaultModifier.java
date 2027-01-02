/*
 * @test
 * @summary JLS 9.6.1: a method declaration in an annotation interface cannot be
 *          default.
 * @compile/fail/ref=AnnotationElementDefaultModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementDefaultModifier.java
 */

@interface AnnotationElementDefaultModifier {
    default int value();
}
