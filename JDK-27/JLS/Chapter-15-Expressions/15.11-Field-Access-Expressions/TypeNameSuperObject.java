/*
 * @test
 * @summary JLS 15.11.2: for a field access expression of the form
 *          T.super.Identifier, it is a compile-time error if T is the class
 *          Object.
 * @compile/fail/ref=TypeNameSuperObject.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeNameSuperObject.java
 */

class AnyBase { int f = 1; }

class ObjectSuperUser extends AnyBase {
    int g() { return Object.super.f; }
}
