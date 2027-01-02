/*
 * @test
 * @summary JLS 8.4.3.1: the obligation to implement an abstract method is
 *          inherited through several levels; a concrete class extending an
 *          abstract intermediate class must still implement the method.
 * @compile/fail/ref=AbstractMethodNotImplementedTransitive.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US AbstractMethodNotImplementedTransitive.java
 */

abstract class Level1 {
    abstract void m();
}

abstract class Level2 extends Level1 {}

class AbstractMethodNotImplementedTransitive extends Level2 {
    // error: not abstract and does not override abstract method m()
}
