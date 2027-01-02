/*
 * @test
 * @summary JLS 8.1.1.1 (Java SE 8): a non-abstract subclass must implement every
 *          inherited abstract method; otherwise it has abstract methods and is a
 *          compile-time error.
 * @compile/fail/ref=AbstractMethodNotImplementedBySubclass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbstractMethodNotImplementedBySubclass.java
 */
abstract class A {
    abstract void m();
}
class B extends A { }   // error: B is not abstract and does not override m()
