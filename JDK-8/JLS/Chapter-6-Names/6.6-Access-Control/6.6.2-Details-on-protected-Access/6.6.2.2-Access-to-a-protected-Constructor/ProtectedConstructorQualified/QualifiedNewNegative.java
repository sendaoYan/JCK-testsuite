/*
 * @test
 * @summary JLS 6.6.2.2 (Java SE 8): a protected constructor is not accessible
 *          outside its package via a qualified class instance creation
 *          expression E.new C(...) even within a subclass of C.
 * @compile Outer.java Base.java SubInner.java
 * @compile/fail/ref=QualifiedNewNegative.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedNewNegative.java
 */

package pcq2;

import pcq1.Outer;

class QualifiedNewNegative extends Outer.Inner {
    QualifiedNewNegative(Outer o) { o.super(1); }

    static Outer.Inner m(Outer o) {
        return o.new Inner(1);   // not permitted outside package
    }
}
