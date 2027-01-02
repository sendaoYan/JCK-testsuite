/*
 * @test
 * @summary JLS 9.6.3: if the repeatable annotation interface A is annotated
 *          with the Documented meta-annotation, its containing annotation interface
 *          must also be annotated with Documented.
 * @compile/fail/ref=RepeatableContainingNotDocumented.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableContainingNotDocumented.java
 */

import java.lang.annotation.Documented;
import java.lang.annotation.Repeatable;

@Documented
@Repeatable(C.class)
@interface A {}

@interface C {
    A[] value();
}
