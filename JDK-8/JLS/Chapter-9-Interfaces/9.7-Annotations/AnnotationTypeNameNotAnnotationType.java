/*
 * @test
 * @summary JLS 9.7.1 (Java SE 8): it is a compile-time error if the TypeName of
 *          an annotation does not specify an annotation type that is accessible
 *          at the point where the annotation appears.
 * @compile/fail/ref=AnnotationTypeNameNotAnnotationType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationTypeNameNotAnnotationType.java
 */

class B {}
@B class AnnotationTypeNameNotAnnotationType {}   // error: incompatible types B and Annotation
