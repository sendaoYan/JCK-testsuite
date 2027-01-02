/*
 * @test
 * @summary JLS 15.12.1: for TypeName.super.Identifier where TypeName denotes
 *          an interface I, it is a compile-time error if I is not a direct
 *          superinterface of the immediately enclosing declaration E.
 * @compile/fail/ref=TypeNameSuperNonDirectInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US TypeNameSuperNonDirectInterface.java
 */

interface GrandIface { default void foo() { } }
interface MidIface extends GrandIface { }

class TypeNameSuperNonDirectInterface implements MidIface {
    public void foo() { }
    void t() {
        GrandIface.super.foo();
    }
}
