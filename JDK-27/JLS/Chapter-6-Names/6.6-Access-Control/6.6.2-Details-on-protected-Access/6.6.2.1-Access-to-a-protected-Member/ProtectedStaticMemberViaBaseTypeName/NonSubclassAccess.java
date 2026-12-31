/*
 * @test
 * @summary JLS 6.6.2.1 (Java SE 27): a protected static member may not be accessed
 *          by a non-subclass in another package (access is permitted only within
 *          the body of a subclass of the declaring class).
 * @compile Base.java
 * @compile/fail/ref=NonSubclassAccess.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US NonSubclassAccess.java
 */

package psb2;

import psb1.Base;

class NonSubclassAccess {
    void m() {
        int v = Base.k;
    }
}
