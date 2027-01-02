/*
 * @test
 * @summary JLS 9.6.1 (Java SE 8): a method declaration in an annotation type
 *          declaration cannot have formal parameters.
 * @compile/fail/ref=AnnotationElementCannotHaveParameters.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationElementCannotHaveParameters.java
 */

@interface A {
    int value(int x);   // error: annotation members cannot have parameters
}
