/*
 * @test
 * @summary JLS 9.8 (Example 9.8-3): Functional<S,T> is a functional interface,
 *          but the parameterization Functional<String,Integer> has distinct
 *          abstract methods m(Class) returning Object, m(Class<?>) returning
 *          String, and m(Class<?>) returning Integer, and cannot be implemented
 *          by a single method such as a lambda body.
 * @compile/fail/ref=FunctionalInterfaceGenericParameterizedNotImplementable.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US FunctionalInterfaceGenericParameterizedNotImplementable.java
 */

interface I { Object m(Class c); }
interface J<S> { S m(Class<?> c); }
interface K<T> { T m(Class<?> c); }
interface FunctionalGen<S, T> extends I, J<S>, K<T> {}

class FunctionalInterfaceGenericParameterizedNotImplementable {
    FunctionalGen<String, Integer> f = (Class c) -> 1;   // error: incompatible return types
}
