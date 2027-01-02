/*
 * @test
 * @summary JLS 15.11.1: the type of the Primary must be a reference type T;
 *          for TypeName.this the type name must denote a lexically enclosing
 *          class, otherwise a compile-time error occurs.
 * @compile/fail/ref=QualifiedThisNotEnclosing.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US QualifiedThisNotEnclosing.java
 */

class EnclosingA { int x = 1; }

class NotEnclosingB {
    class Inner {
        int m() { return EnclosingA.this.x; }
    }
}
