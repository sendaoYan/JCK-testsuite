/*
 * @test
 * @summary JLS 6.1: to the left of the "(" in a constructor declaration is a
 *          non-generic context, so a constructor is named Box, not Box<T>.
 * @compile/fail/ref=ConstructorNameParameterizedType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConstructorNameParameterizedType.java
 */

class Box<T> {
    Box<T>(T t) {}   // error: type parameters are not allowed in a constructor name
}
