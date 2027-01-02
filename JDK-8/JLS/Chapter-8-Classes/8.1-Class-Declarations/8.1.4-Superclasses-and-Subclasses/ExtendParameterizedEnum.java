/*
 * @test
 * @summary JLS 8.1.4 (Java SE 8): it is a compile-time error if the ClassType in
 *          an extends clause names any invocation of the class Enum. The type
 *          argument Y satisfies Enum's bound E extends Enum<E>, so the only
 *          error is subclassing Enum.
 * @compile/fail/ref=ExtendParameterizedEnum.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExtendParameterizedEnum.java
 */
class ExtendParameterizedEnum extends java.lang.Enum<ExtendParameterizedEnum> { }
