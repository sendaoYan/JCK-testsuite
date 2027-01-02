/*
 * @test
 * @summary JLS 9.6.3 (Java SE 8): the containing annotation type TC must be
 *          retained for at least as long as T; a SOURCE container for a
 *          RUNTIME repeatable annotation is a compile-time error.
 * @compile/fail/ref=RepeatableContainerRetentionShorter.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableContainerRetentionShorter.java
 */

import java.lang.annotation.*;

@Retention(RetentionPolicy.SOURCE)
@interface Foos {
    Foo[] value();
}
@Retention(RetentionPolicy.RUNTIME)
@Repeatable(Foos.class)
@interface Foo {}   // error: retention of Foos is shorter than Foo
