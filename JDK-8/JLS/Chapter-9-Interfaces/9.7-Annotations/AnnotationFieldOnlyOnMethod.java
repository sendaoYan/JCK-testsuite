/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): it is a compile-time error if an annotation of
 *          type T is syntactically a modifier for a declaration whose context
 *          is not among the contexts where T is applicable (and T is not
 *          applicable in type contexts).
 * @compile/fail/ref=AnnotationFieldOnlyOnMethod.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationFieldOnlyOnMethod.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.FIELD)
@interface AnnotationFieldOnlyOnMethodA {}

class AnnotationFieldOnlyOnMethod {
    @AnnotationFieldOnlyOnMethodA void m() {}
}   // error: FIELD annotation not applicable to method declaration or type contexts
