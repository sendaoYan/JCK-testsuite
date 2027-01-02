/*
 * @test
 * @summary JLS 8.1.3 (Java SE 8): it is a compile-time error if an inner class
 *          declares a static initializer.
 * @compile/fail/ref=InnerClassStaticInitializer.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InnerClassStaticInitializer.java
 */
class Outer {
    class Inner {
        static { }   // error: inner classes cannot have static declarations
    }
}
