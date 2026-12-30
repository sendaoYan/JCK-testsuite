/*
 * @test
 * @summary JLS 8.8.9 (Java SE 8): the default constructor has no throws clause, so it
 *          is a compile-time error if the superclass no-arg constructor it implicitly
 *          invokes declares a checked exception.
 * @compile/fail/ref=DefaultConstructorThrows.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US DefaultConstructorThrows.java
 */

class DefaultConstructorThrows {
    static class Base {
        Base() throws java.io.IOException {}
    }
    static class Sub extends Base {   // error: unreported exception IOException in default constructor
    }
}
