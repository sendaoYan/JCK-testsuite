/*
 * @test
 * @summary JLS 9.7.5 (Java SE 8) / Example 9.6.3-2: a repeatable annotation may
 *          be repeated only where both it and its containing annotation type
 *          are applicable; with annotation Foo targeted at TYPE and its
 *          container at ANNOTATION_TYPE, repeating Foo on an interface is a
 *          compile-time error.
 * @compile/fail/ref=RepeatableTargetNotApplicable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableTargetNotApplicable.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Repeatable(FooCont.class)
@interface FooR {}

@Target(ElementType.ANNOTATION_TYPE)
@interface FooCont { FooR[] value(); }

@FooR @FooR
interface RepeatableTargetNotApplicable {}   // error: container not applicable to interface declaration
