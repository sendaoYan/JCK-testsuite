/*
 * @test
 * @summary JLS 9.7.1 (Java SE 8): for an element of primitive type or String,
 *          the element value must be a constant expression; a non-final static
 *          field is not a constant expression.
 * @compile/fail/ref=AnnotationValueNonConstant.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationValueNonConstant.java
 */

@interface A {
    int x();
}
class AnnotationValueNonConstant {
    static int y = 1;
    @A(x = y) static class D {}   // error: attribute value must be constant
}
