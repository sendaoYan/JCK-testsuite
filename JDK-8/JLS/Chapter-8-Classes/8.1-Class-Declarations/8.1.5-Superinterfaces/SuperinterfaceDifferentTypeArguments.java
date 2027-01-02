/*
 * @test
 * @summary JLS 8.1.5 (Java SE 8): a class may not at the same time be a subtype
 *          of two different parameterizations of the same generic interface, or
 *          a subtype of a parameterization of a generic interface and the raw
 *          type naming that same interface.
 * @compile/fail/ref=SuperinterfaceDifferentTypeArguments.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperinterfaceDifferentTypeArguments.java
 */
interface I<T> { }
class B implements I<Integer> { }
class C extends B implements I<String> { }   // error: I<String> and I<Integer>
class D extends B implements I { }           // error: raw I and I<Integer>
