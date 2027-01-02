/*
 * @test
 * @summary JLS 9.6.4.4 (Java SE 8): Override in an interface is allowed only
 *          for methods override-equivalent to a public method of Object;
 *          Object.clone is protected, so Override Object clone() in an
 *          interface is a compile-time error.
 * @compile/fail/ref=OverrideInInterfaceClone.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US OverrideInInterfaceClone.java
 */

interface Quux {
    @Override Object clone();   // error: does not override or implement a method from a supertype
}
