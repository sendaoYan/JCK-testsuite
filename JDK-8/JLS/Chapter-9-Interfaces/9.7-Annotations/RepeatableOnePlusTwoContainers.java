/*
 * @test
 * @summary JLS 9.7.5 (Java SE 8): it is a compile-time error if, in a
 *          declaration context, there is one annotation of a repeatable
 *          annotation type T and multiple annotations of T's containing
 *          annotation type.
 * @compile/fail/ref=RepeatableOnePlusTwoContainers.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableOnePlusTwoContainers.java
 */

import java.lang.annotation.Repeatable;

@Repeatable(Fc2.class)
@interface F2 { int v(); }

@interface Fc2 { F2[] value(); }

@F2(v=1) @Fc2({@F2(v=2)}) @Fc2({@F2(v=3)})
class RepeatableOnePlusTwoContainers {}
