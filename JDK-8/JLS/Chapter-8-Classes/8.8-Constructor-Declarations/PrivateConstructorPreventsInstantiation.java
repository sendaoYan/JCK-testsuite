/*
 * @test
 * @summary JLS 8.8.10 (Example 8.8.10-1): declaring all constructors private
 *          prevents instantiation of a class from outside the class declaration.
 * @compile/fail/ref=PrivateConstructorPreventsInstantiation.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US PrivateConstructorPreventsInstantiation.java
 */

class ClassOnly {
    private ClassOnly() {}
}

class PrivateConstructorPreventsInstantiation {
    ClassOnly c = new ClassOnly();   // error: ClassOnly() has private access
}
