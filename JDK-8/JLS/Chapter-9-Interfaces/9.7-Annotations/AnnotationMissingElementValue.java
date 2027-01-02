/*
 * @test
 * @summary JLS 9.7.1 (Java SE 8): a normal annotation must contain an
 *          element-value pair for every element of the corresponding annotation
 *          type, except for those elements with default values.
 * @compile/fail/ref=AnnotationMissingElementValue.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationMissingElementValue.java
 */

@interface A {
    int x();
}
@A() class AnnotationMissingElementValue {}   // error: annotation A is missing value for element x
