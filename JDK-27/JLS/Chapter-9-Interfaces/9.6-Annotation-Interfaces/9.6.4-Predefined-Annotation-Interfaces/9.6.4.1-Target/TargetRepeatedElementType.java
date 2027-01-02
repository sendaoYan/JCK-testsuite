/*
 * @test
 * @summary JLS 9.6.4.1: it is a compile-time error if the same enum constant
 *          appears more than once in the value element of an annotation of
 *          type java.lang.annotation.Target.
 * @compile/fail/ref=TargetRepeatedElementType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TargetRepeatedElementType.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.METHOD})
@interface A {}
