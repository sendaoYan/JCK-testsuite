/*
 * @test
 * @summary JLS 8.1.4 (Java SE 8): it is a compile-time error if the ClassType in
 *          an extends clause names the class Enum.
 * @compile/fail/ref=ExtendEnum.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExtendEnum.java
 */
class ExtendEnum extends Enum { }
