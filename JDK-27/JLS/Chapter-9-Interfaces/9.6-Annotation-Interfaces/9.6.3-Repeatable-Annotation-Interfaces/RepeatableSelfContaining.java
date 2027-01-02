/*
 * @test
 * @summary JLS 9.6.3: an annotation interface cannot specify itself as its
 *          containing annotation interface.
 * @compile/fail/ref=RepeatableSelfContaining.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableSelfContaining.java
 */

import java.lang.annotation.Repeatable;

@Repeatable(A.class)
@interface A {}
