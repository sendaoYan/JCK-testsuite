/*
 * @test
 * @summary JLS 6.6.1 (Java SE 8): an array type is accessible if and only if
 *          its element type is accessible; an array of a package-private class
 *          is not accessible from another package.
 * @compile PkgHidden.java PubType.java
 * @compile/fail/ref=ArrayOfInaccessibleElementNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ArrayOfInaccessibleElementNegative.java
 */

package pacc2;

class ArrayOfInaccessibleElementNegative {
    pacc1.PkgHidden[] arr;
}
