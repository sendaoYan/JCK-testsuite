/*
 * @test
 * @summary JLS 8.1.5 (Java SE 8): each InterfaceType in an implements clause
 *          must name an accessible interface type.
 * @compile/fail/ref=ImplementsInaccessibleInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InaccessibleInterface.java ImplementsInaccessibleInterface.java
 */
package p2;

class ImplementsInaccessibleInterface implements p1.InaccessibleInterface {
    public void m() { }
}
