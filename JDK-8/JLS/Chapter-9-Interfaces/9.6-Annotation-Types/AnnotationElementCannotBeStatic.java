/*
 * @test
 * @summary JLS 9.6.1 (Java SE 8): by virtue of the annotation type element
 *          modifier production, a method declaration in an annotation type
 *          cannot be static.
 * @compile/fail/ref=AnnotationElementCannotBeStatic.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementCannotBeStatic.java
 */

@interface A {
    static int value();   // error: modifier static not allowed here
}
