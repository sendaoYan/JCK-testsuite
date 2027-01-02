/*
 * @test
 * @summary JLS 9.6.3 (Java SE 8): if the declaration of T has an Inherited
 *          annotation, the declaration of the containing annotation type TC
 *          must also have an Inherited annotation.
 * @compile/fail/ref=RepeatableContainerNotInherited.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableContainerNotInherited.java
 */

import java.lang.annotation.*;

@Inherited
@Repeatable(Foos.class)
@interface Foo {}
@interface Foos {
    Foo[] value();
}
