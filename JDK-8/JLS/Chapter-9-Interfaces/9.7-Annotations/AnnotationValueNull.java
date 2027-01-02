/*
 * @test
 * @summary JLS 9.7.1 (Java SE 8): an element value must not be null; null is
 *          not commensurate with any annotation element type and is not a
 *          constant expression for a String element.
 * @compile/fail/ref=AnnotationValueNull.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationValueNull.java
 */

@interface A {
    String x();
}
@A(x = null) class AnnotationValueNull {}   // error: attribute value must be constant
