/*
 * @test
 * @summary JLS 9.7.5 (Java SE 8) / Example 9.6.3-2: with annotation Foo targeted
 *          at TYPE and its container at ANNOTATION_TYPE, repeating Foo on an
 *          annotation type declaration is legal because both are applicable there.
 * @compile RepeatableTargetApplicableOnAnnotationType.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Repeatable(FooCont2.class)
@interface FooR2 {}

@Target(ElementType.ANNOTATION_TYPE)
@interface FooCont2 { FooR2[] value(); }

@FooR2 @FooR2
@interface RepeatableTargetApplicableOnAnnotationType {}
