/*
 * @test
 * @summary JLS 15.8.2 (Java SE 8): "It is a compile-time error if the named
 *          type is ... a parameterized type (§4.5) ..."
 * @compile/fail/ref=ClassLiteralParameterizedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ClassLiteralParameterizedType.java
 */

import java.util.List;

class ClassLiteralParameterizedType {
    Class<?> p = List<String>.class;   // error: syntax does not allow a class literal on a parameterized type
}
