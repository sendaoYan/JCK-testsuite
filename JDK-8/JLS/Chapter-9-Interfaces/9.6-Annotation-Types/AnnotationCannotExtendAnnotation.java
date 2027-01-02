/*
 * @test
 * @summary JLS 9.6 (Java SE 8): by virtue of the annotation type declaration
 *          syntax, no extends clause is permitted; it is a compile-time error
 *          for an annotation type to declare a superinterface.
 * @compile/fail/ref=AnnotationCannotExtendAnnotation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationCannotExtendAnnotation.java
 */

@interface B {}
@interface A extends B {}   // error: annotation type declaration cannot have an extends clause
