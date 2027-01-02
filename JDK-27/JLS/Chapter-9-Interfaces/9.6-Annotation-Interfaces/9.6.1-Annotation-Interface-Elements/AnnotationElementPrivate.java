/*
 * @test
 * @summary JLS 9.6.1: a method declaration in an annotation interface cannot be
 *          private.
 * @compile/fail/ref=AnnotationElementPrivate.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementPrivate.java
 */

@interface AnnotationElementPrivate {
    private int value();
}
