/*
 * @test
 * @summary JLS 15.8.4 (Java SE 8): a qualified this expression TypeName.this
 *          is a compile-time error if it occurs in a class or interface which
 *          is not an inner class of TypeName or TypeName itself.
 * @compile/fail/ref=QualifiedThisNotEnclosing.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedThisNotEnclosing.java
 */

class EnclosingType {
    int x;
}

class QualifiedThisNotEnclosing {
    int y = EnclosingType.this.x;   // error: not an enclosing class
}
