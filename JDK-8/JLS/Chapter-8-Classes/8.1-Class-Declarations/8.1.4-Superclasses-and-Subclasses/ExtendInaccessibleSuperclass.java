/*
 * @test
 * @summary JLS 8.1.4 (Java SE 8): the ClassType in an extends clause must name
 *          an accessible class type; a package-private class in another
 *          package is not accessible.
 * @compile/fail/ref=ExtendInaccessibleSuperclass.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InaccessibleSuperclass.java ExtendInaccessibleSuperclass.java
 */
package p2;

class ExtendInaccessibleSuperclass extends p1.InaccessibleSuperclass { }
