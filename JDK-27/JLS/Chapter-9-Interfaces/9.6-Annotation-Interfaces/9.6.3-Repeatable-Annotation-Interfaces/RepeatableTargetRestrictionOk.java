/*
 * @test
 * @summary JLS 9.6.3 (Example 9.6.3-2): a repeatable annotation whose
 *          target is TYPE and whose containing annotation targets ANNOTATION_TYPE
 *          may be repeated on an annotation interface declaration, because
 *          ANNOTATION_TYPE is allowed when TYPE is present.
 * @compile RepeatableTargetRestrictionOk.java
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
@interface Ok {}
