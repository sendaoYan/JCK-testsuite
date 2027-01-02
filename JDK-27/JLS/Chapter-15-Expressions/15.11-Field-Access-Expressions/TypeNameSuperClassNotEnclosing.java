/*
 * @test
 * @summary JLS 15.11.2: for T.super.Identifier, U (the immediately enclosing
 *          declaration) must be an inner class of T or T itself; being a
 *          subclass of T is not sufficient, so a compile-time error occurs.
 * @compile/fail/ref=TypeNameSuperClassNotEnclosing.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeNameSuperClassNotEnclosing.java
 */

class SuperBase { int f = 1; }

class SubUser extends SuperBase {
    class Inner {
        int g() { return SuperBase.super.f; }
    }
}
