/*
 * @test
 * @summary JLS 8.4.8.4 (Java SE 8): it is a compile-time error if a class
 *          inherits a default method whose signature is override-equivalent
 *          with an abstract method inherited from an interface; the exception
 *          for an abstract method declared in a superclass does not apply.
 * @compile/fail/ref=InheritAbstractAndDefaultConflict.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InheritAbstractAndDefaultConflict.java
 */
interface A {
    default void m() { }
}
interface B {
    void m();
}
abstract class C implements A, B { }   // error: types A and B are incompatible
