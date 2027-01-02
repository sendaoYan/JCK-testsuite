/*
 * @test
 * @summary JLS 9.1.3 (Java SE 8): the InterfaceType in the extends clause of an
 *          interface must be accessible from the interface being declared; a
 *          package-access interface of another package is not accessible.
 * @compile/fail/ref=InterfaceExtendsInaccessibleInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US p1/PkgIface.java InterfaceExtendsInaccessibleInterface.java
 */

interface Sub extends p1.PkgIface {}   // error: p1.PkgIface is not public in p1
