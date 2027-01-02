/*
 * @test
 * @summary JLS 15.13.2: for each checked exception type X in the throws
 *          clause of the invocation type of the compile-time declaration, X
 *          or a superclass of X must be mentioned in the throws clause of the
 *          function type of the target type, or a compile-time error occurs.
 * @compile/fail/ref=MethodReferenceUncheckedThrownType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US MethodReferenceUncheckedThrownType.java
 */

import java.util.function.Function;

class MethodReferenceUncheckedThrownType {
    Function<String, Class<?>> f = Class::forName;
}
