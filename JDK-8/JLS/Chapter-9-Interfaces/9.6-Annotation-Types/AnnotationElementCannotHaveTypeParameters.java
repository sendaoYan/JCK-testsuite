/*
 * @test
 * @summary JLS 9.6.1 (Java SE 8): a method declaration in an annotation type
 *          declaration cannot have type parameters.
 * @compile/fail/ref=AnnotationElementCannotHaveTypeParameters.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementCannotHaveTypeParameters.java
 */

@interface A {
    <T> int value();   // error: annotation members cannot have type parameters
}
