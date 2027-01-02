/*
 * @test
 * @summary JLS 9.6.3 (Java SE 8): any method declared by the containing
 *          annotation type TC other than value() must have a default value.
 * @compile/fail/ref=RepeatableContainerElementNonDefault.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableContainerElementNonDefault.java
 */

import java.lang.annotation.Repeatable;

@interface Foos {
    Foo[] value();
    int other();   // error: element other() has no default value
}
@Repeatable(Foos.class)
@interface Foo {}
