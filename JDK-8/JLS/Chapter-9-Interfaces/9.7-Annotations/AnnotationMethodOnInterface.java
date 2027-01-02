/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): it is a compile-time error if an annotation of
 *          type T is syntactically a modifier for a declaration whose context
 *          is not among the contexts where T is applicable (and T is not
 *          applicable in type contexts).
 * @compile/fail/ref=AnnotationMethodOnInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationMethodOnInterface.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@interface AnnotationMethodOnInterfaceA {}

@AnnotationMethodOnInterfaceA
interface AnnotationMethodOnInterface {}   // error: METHOD annotation not applicable to interface declaration or type contexts
