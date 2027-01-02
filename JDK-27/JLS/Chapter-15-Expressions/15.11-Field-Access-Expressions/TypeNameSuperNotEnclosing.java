/*
 * @test
 * @summary JLS 15.11.2: for T.super.Identifier, let U be the immediately
 *          enclosing class or interface declaration of the field access
 *          expression; it is a compile-time error if U is not an inner class
 *          of T or T itself.
 * @compile/fail/ref=TypeNameSuperNotEnclosing.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeNameSuperNotEnclosing.java
 */

class SuperTarget { int f = 1; }

class UnrelatedUser {
    int g() { return SuperTarget.super.f; }
}
