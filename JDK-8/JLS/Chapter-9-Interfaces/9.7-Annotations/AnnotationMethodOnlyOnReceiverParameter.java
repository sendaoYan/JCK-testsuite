/*
 * @test
 * @summary JLS 9.7.4 (Java SE 8): an annotation syntactically used as a modifier
 *          for a receiver parameter must be applicable in type contexts; a
 *          METHOD-only annotation is a compile-time error.
 * @compile/fail/ref=AnnotationMethodOnlyOnReceiverParameter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AnnotationMethodOnlyOnReceiverParameter.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@interface MethodOnlyR {}

class AnnotationMethodOnlyOnReceiverParameter {
    void m(@MethodOnlyR AnnotationMethodOnlyOnReceiverParameter this) {}   // error: not applicable to type contexts
}
