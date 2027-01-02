/*
 * @test
 * @summary JLS 15.13 (Java SE 8): for ArrayType :: new, "ArrayType must
 *          denote a type that is reifiable (§4.7), or a compile-time error
 *          occurs."
 * @compile/fail/ref=MethodReferenceNonReifiableArray.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceNonReifiableArray.java
 */

import java.util.List;
import java.util.function.Function;

class MethodReferenceNonReifiableArray {
    Function<Integer, List<String>[]> g = List<String>[]::new;   // error: generic array creation
}
