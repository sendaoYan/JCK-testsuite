/*
 * @test
 * @summary JLS 9.6.3: if the repeatable annotation interface A is annotated
 *          with the Inherited meta-annotation, its containing annotation interface
 *          must also be annotated with Inherited.
 * @compile/fail/ref=RepeatableContainingNotInherited.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableContainingNotInherited.java
 */

import java.lang.annotation.Inherited;
import java.lang.annotation.Repeatable;

@Inherited
@Repeatable(C.class)
@interface A {}

@interface C {
    A[] value();
}
