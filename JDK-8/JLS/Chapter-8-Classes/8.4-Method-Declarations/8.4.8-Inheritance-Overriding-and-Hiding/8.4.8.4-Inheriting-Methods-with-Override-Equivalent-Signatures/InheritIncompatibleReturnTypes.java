/*
 * @test
 * @summary JLS 8.4.8.4 (Java SE 8): one of the inherited override-equivalent
 *          methods must be return-type-substitutable for every other inherited
 *          method; long and int are not, so the class is a compile-time error.
 * @compile/fail/ref=InheritIncompatibleReturnTypes.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InheritIncompatibleReturnTypes.java
 */
interface X {
    long m();
}
interface Y {
    int m();
}
abstract class C implements X, Y { }   // error: incompatible return types
