/*
 * @test
 * @summary JLS 15.8.4: in a qualified this expression TypeName.this, the
 *          TypeName must denote a lexically enclosing class; a sibling nested
 *          class is not an enclosing class of the current class, so it is a
 *          compile-time error.
 * @compile/fail/ref=QualifiedThisNotEnclosingSibling.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedThisNotEnclosingSibling.java
 */

class OuterForSibling {
    class A { }
    class B { Object o = A.this; }
}
