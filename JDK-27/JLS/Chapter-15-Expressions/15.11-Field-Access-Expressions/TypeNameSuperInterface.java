/*
 * @test
 * @summary JLS 15.11.2: for a field access expression of the form
 *          T.super.Identifier, it is a compile-time error if T is an
 *          interface.
 * @compile/fail/ref=TypeNameSuperInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeNameSuperInterface.java
 */

interface SuperIfaceField { int x = 1; }

class IfaceSuperUser implements SuperIfaceField {
    class Inner {
        int g() { return SuperIfaceField.super.x; }
    }
}
