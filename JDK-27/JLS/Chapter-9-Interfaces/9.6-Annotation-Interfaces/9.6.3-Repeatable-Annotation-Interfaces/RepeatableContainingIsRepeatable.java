/*
 * @test
 * @summary JLS 9.6.3 (Example 9.6.3-3): an annotation interface AC may be the
 *          containing annotation interface of some annotation interface A
 *          while also having its own containing annotation interface SC; a
 *          containing annotation interface may itself be repeatable.
 * @compile RepeatableContainingIsRepeatable.java
 */

import java.lang.annotation.Repeatable;

@Repeatable(FooContainer.class)
@interface Foo {
    int value();
}

@Repeatable(FooContainerContainer.class)
@interface FooContainer {
    Foo[] value();
}

@interface FooContainerContainer {
    FooContainer[] value();
}

@FooContainer({@Foo(1)}) @FooContainer({@Foo(2)})
class Test {}
