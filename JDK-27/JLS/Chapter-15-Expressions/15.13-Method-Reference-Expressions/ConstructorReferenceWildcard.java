/*
 * @test
 * @summary JLS 15.13.1: for ClassType::new the type arguments must not
 *          contain wildcards; a wildcard type argument is a compile-time
 *          error.
 * @compile/fail/ref=ConstructorReferenceWildcard.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorReferenceWildcard.java
 */

import java.util.function.Supplier;

class Box<T> { Box() { } }

class ConstructorReferenceWildcard {
    Supplier<Box<?>> s = Box<?>::new;
}
