/*
 * @test
 * @summary JLS 9.6.1 (Java SE 8): a method declaration in an annotation type
 *          declaration cannot have a throws clause.
 * @compile/fail/ref=AnnotationElementCannotThrow.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementCannotThrow.java
 */

@interface A {
    int value() throws Exception;   // error: throws clause not allowed in annotation type declaration
}
