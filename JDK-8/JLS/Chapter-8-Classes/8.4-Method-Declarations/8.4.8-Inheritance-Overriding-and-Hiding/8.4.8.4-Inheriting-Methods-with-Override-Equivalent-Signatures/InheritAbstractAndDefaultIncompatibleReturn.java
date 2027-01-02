/*
 * @test
 * @summary JLS 8.4.8.4 (Java SE 8): when an abstract method declared in a
 *          superclass is override-equivalent with a default method from an
 *          interface, the class inherits all of them and one must be
 *          return-type-substitutable for every other; long is not
 *          return-type-substitutable for int.
 * @compile/fail/ref=InheritAbstractAndDefaultIncompatibleReturn.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InheritAbstractAndDefaultIncompatibleReturn.java
 */
interface X {
    default int m() { return 1; }
}
abstract class A {
    abstract long m();
}
abstract class C extends A implements X { }   // error: incompatible return types
