/*
 * @test
 * @summary JLS 9.7.5 (Java SE 8): it is a compile-time error if, in a
 *          declaration context, there are multiple annotations of a repeatable
 *          annotation type T and any annotation of T's containing annotation
 *          type.
 * @compile/fail/ref=RepeatableRepeatedAndContainerPresent.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableRepeatedAndContainerPresent.java
 */

import java.lang.annotation.Repeatable;

@Repeatable(Fc.class)
@interface F { int v(); }

@interface Fc { F[] value(); }

@F(v=0) @F(v=1) @Fc({@F(v=2)})
class RepeatableRepeatedAndContainerPresent {}
