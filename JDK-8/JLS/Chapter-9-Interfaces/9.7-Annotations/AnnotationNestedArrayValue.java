/*
 * @test
 * @summary JLS 9.7.1 (Java SE 8): an ElementValueArrayInitializer may not
 *          contain nested initializers, because nested array types are not
 *          permitted as annotation element types.
 * @compile/fail/ref=AnnotationNestedArrayValue.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationNestedArrayValue.java
 */

@interface A {
    int[] v();
}
@A(v = {{1}}) class AnnotationNestedArrayValue {}   // error: annotation value not of an allowable type
