/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): it is a compile-time error if an annotation of
 *          type T is syntactically a modifier for a declaration whose context
 *          is not among the contexts where T is applicable (and T is not
 *          applicable in type contexts).
 * @compile/fail/ref=AnnotationPackageTargetOnClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationPackageTargetOnClass.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.PACKAGE)
@interface AnnotationPackageTargetOnClassA {}

@AnnotationPackageTargetOnClassA
class AnnotationPackageTargetOnClass {}   // error: PACKAGE annotation not applicable to class declaration or type contexts
