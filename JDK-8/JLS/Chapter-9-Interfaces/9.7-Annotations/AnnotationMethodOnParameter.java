/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): it is a compile-time error if an annotation of
 *          type T is syntactically a modifier for a declaration whose context
 *          is not among the contexts where T is applicable (and T is not
 *          applicable in type contexts).
 * @compile/fail/ref=AnnotationMethodOnParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationMethodOnParameter.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@interface AnnotationMethodOnParameterA {}

class AnnotationMethodOnParameter {
    void n(@AnnotationMethodOnParameterA int p) {}
}   // error: METHOD annotation not applicable to formal parameter declaration or type contexts
