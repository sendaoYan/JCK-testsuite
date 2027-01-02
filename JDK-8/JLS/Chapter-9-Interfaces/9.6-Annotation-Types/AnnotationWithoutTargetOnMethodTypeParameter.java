/*
 * @test
 * @summary JLS 9.6.4.1 (Java SE 8): if Target is not present on the
 *          declaration of an annotation type T, then T is applicable in all
 *          declaration contexts except type parameter declarations, and in no
 *          type contexts.
 * @compile/fail/ref=AnnotationWithoutTargetOnMethodTypeParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationWithoutTargetOnMethodTypeParameter.java
 */

@interface A {}
class C {
    <@A T> void m() {}   // error: annotation type not applicable to this kind of declaration
}
