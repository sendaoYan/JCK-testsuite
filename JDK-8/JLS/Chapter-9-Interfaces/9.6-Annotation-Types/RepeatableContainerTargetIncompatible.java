/*
 * @test
 * @summary JLS 9.6.3 (Java SE 8): T must be applicable to at least the same
 *          kinds of program element as its containing annotation type TC; a
 *          container applicable only to annotation types cannot contain
 *          repetitions of T on an interface declaration.
 * @compile/fail/ref=RepeatableContainerTargetIncompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableContainerTargetIncompatible.java
 */

import java.lang.annotation.*;

@Target(ElementType.ANNOTATION_TYPE)
@interface Foos {
    Foo[] value();
}
@Repeatable(Foos.class)
@interface Foo {}
@Foo @Foo interface X {}   // error: Foos is not applicable here
