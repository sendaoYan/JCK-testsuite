/*
 * @test
 * @summary JLS 9.6.3: a containing annotation interface AC must be retained for
 *          at least as long as the repeatable annotation interface A.
 * @compile/fail/ref=RepeatableContainingRetentionTooShort.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableContainingRetentionTooShort.java
 */

import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@Repeatable(C.class)
@interface A {}

@Retention(RetentionPolicy.CLASS)
@interface C {
    A[] value();
}
