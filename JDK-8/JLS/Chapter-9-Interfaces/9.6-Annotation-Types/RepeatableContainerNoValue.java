/*
 * @test
 * @summary JLS 9.6.3 (Java SE 8): it is a compile-time error if an annotation
 *          type T is annotated with Repeatable whose value element indicates
 *          a type that is not a containing annotation type of T; an annotation
 *          type with no value() element is not a containing annotation type.
 * @compile/fail/ref=RepeatableContainerNoValue.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US RepeatableContainerNoValue.java
 */

import java.lang.annotation.Repeatable;

@interface Foo2 {}
@Repeatable(Foo2.class)
@interface Foo {}   // error: Foo2 has no value() method
