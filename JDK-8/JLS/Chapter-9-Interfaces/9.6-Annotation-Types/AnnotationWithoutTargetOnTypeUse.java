/*
 * @test
 * @summary JLS 9.6.4.1 (Java SE 8): if Target is not present on the
 *          declaration of an annotation type T, then T is applicable in all
 *          declaration contexts except type parameter declarations, and in no
 *          type contexts.
 * @compile/fail/ref=AnnotationWithoutTargetOnTypeUse.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationWithoutTargetOnTypeUse.java
 */

import java.util.List;

@interface A {}
class C {
    List<@A String> f;   // error: annotation type not applicable to this kind of declaration
}
