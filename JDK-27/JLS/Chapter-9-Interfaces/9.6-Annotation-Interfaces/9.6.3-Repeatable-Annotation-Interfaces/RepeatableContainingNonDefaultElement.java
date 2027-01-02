/*
 * @test
 * @summary JLS 9.6.3: an annotation interface AC is a containing annotation
 *          interface of A only if any methods declared by AC other than value()
 *          have a default value.
 * @compile/fail/ref=RepeatableContainingNonDefaultElement.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableContainingNonDefaultElement.java
 */

import java.lang.annotation.Repeatable;

@Repeatable(C.class)
@interface A {}

@interface C {
    A[] value();
    int other();   // error: no default value
}
