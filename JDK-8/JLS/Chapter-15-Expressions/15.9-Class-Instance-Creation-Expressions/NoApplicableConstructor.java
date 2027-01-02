/*
 * @test
 * @summary JLS 15.9.3 (Java SE 8): "It is a compile-time error if an argument
 *          to a class instance creation expression is not compatible with its
 *          target type"; when no constructor is applicable a compile-time
 *          error occurs.
 * @compile/fail/ref=NoApplicableConstructor.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NoApplicableConstructor.java
 */

class StringCtor {
    StringCtor(String s) { }
}

class NoApplicableConstructor {
    Object o = new StringCtor(1);   // error: no suitable constructor found for StringCtor(int)
}
