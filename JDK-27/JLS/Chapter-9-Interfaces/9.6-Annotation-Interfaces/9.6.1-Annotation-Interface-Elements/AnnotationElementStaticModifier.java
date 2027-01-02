/*
 * @test
 * @summary JLS 9.6.1: a method declaration in an annotation interface cannot be
 *          static.
 * @compile/fail/ref=AnnotationElementStaticModifier.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementStaticModifier.java
 */

@interface AnnotationElementStaticModifier {
    static int value();
}
