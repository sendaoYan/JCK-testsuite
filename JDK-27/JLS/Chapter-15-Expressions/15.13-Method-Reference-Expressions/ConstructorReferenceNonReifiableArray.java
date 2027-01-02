/*
 * @test
 * @summary JLS 15.13.1: an ArrayType::new method reference requires the
 *          component type to be reifiable; creating an array of a
 *          parameterized type is a compile-time error.
 * @compile/fail/ref=ConstructorReferenceNonReifiableArray.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorReferenceNonReifiableArray.java
 */

import java.util.List;
import java.util.function.IntFunction;

class ConstructorReferenceNonReifiableArray {
    IntFunction<List<String>[]> g = List<String>[]::new;
}
