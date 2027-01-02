/*
 * @test
 * @summary JLS 9.6.1 (Java SE 8): by virtue of the annotation type element
 *          modifier production, a method declaration in an annotation type
 *          cannot be default.
 * @compile/fail/ref=AnnotationElementCannotBeDefault.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementCannotBeDefault.java
 */

@interface A {
    default int value();   // error: modifier default not allowed here
}
