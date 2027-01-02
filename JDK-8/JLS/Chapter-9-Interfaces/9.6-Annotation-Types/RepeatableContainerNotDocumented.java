/*
 * @test
 * @summary JLS 9.6.3 (Java SE 8): if the declaration of T has a Documented
 *          annotation, the declaration of the containing annotation type TC
 *          must also have a Documented annotation.
 * @compile/fail/ref=RepeatableContainerNotDocumented.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableContainerNotDocumented.java
 */

import java.lang.annotation.*;

@Documented
@Repeatable(Foos.class)
@interface Foo {}
@interface Foos {
    Foo[] value();
}
