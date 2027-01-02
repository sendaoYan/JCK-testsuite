/*
 * @test
 * @summary JLS 6.4.1 (Java SE 8): a single-type-import of java.util.Vector
 *          shadows the top level type shadowpkg.Vector declared in another
 *          compilation unit of the same package, so Vector.marker (a member of
 *          shadowpkg.Vector) does not resolve.
 * @compile Vector.java
 * @compile/fail/ref=UseVectorNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UseVectorNegative.java
 */

package shadowpkg;

import java.util.Vector;

class UseVectorNegative {
    int x = Vector.marker;
}
