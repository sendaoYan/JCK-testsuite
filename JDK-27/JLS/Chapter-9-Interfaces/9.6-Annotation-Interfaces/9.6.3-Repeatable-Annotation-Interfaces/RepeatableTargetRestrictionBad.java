/*
 * @test
 * @summary JLS 9.6.3 (Example 9.6.3-2): repeating a Target(TYPE) annotation on an
 *          ordinary interface declaration is illegal when its containing
 *          annotation is only applicable to ANNOTATION_TYPE.
 * @compile/fail/ref=RepeatableTargetRestrictionBad.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableTargetRestrictionBad.java
 */

import java.lang.annotation.ElementType;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Repeatable(FooContainer.class)
@interface Foo {}

@Target(ElementType.ANNOTATION_TYPE)
@interface FooContainer {
    Foo[] value();
}

@Foo @Foo
interface Bad {}   // error: implicit FooContainer is not applicable to TYPE
