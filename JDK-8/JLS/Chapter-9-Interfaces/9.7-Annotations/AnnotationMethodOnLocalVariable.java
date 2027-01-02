/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): it is a compile-time error if an annotation of
 *          type T is syntactically a modifier for a declaration whose context
 *          is not among the contexts where T is applicable (and T is not
 *          applicable in type contexts).
 * @compile/fail/ref=AnnotationMethodOnLocalVariable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationMethodOnLocalVariable.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@interface AnnotationMethodOnLocalVariableA {}

class AnnotationMethodOnLocalVariable {
    void m() { @AnnotationMethodOnLocalVariableA int x = 1; }
}   // error: METHOD annotation not applicable to local variable declaration or type contexts
