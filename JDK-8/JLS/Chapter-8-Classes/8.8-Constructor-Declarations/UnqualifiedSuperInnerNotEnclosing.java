/*
 * @test
 * @summary JLS 8.8.7.1 (Java SE 8): an unqualified superclass constructor
 *          invocation is a compile-time error if the direct superclass S is an
 *          inner member class that is not a member of a lexically enclosing
 *          type declaration of the class.
 * @compile/fail/ref=UnqualifiedSuperInnerNotEnclosing.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US UnqualifiedSuperInnerNotEnclosing.java
 */

class EnclosingOuter { class Inner {} }

class UnqualifiedSuperInnerNotEnclosing extends EnclosingOuter.Inner {
    UnqualifiedSuperInnerNotEnclosing() { super(); }   // error: enclosing instance required
}
