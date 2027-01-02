/*
 * @test
 * @summary JLS 15.11.2: for a field access expression of the form
 *          super.Identifier, it is a compile-time error if the immediately
 *          enclosing class or interface declaration is an interface.
 * @compile/fail/ref=SuperFieldInInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperFieldInInterface.java
 */

interface SuperFieldInInterface {
    default void m() { int y = super.x; }
}
