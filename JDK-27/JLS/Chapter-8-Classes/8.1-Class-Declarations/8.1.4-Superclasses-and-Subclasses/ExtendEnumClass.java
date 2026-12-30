/*
 * @test
 * @summary JLS 8.1.4: the class Enum can only be extended by an enum class;
 *          extending it from a normal class is a compile-time error.
 * @compile/fail/ref=ExtendEnumClass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ExtendEnumClass.java
 */

class ExtendEnumClass extends Enum<ExtendEnumClass> {}   // error: cannot extend Enum
