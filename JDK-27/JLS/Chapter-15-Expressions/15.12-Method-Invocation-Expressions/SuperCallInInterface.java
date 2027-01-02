/*
 * @test
 * @summary JLS 15.12.1: for a method invocation of the form
 *          super.Identifier, it is a compile-time error if the immediately
 *          enclosing class or interface declaration E is an interface.
 * @compile/fail/ref=SuperCallInInterface.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US SuperCallInInterface.java
 */

interface SuperCallInInterface {
    default void m() { super.toString(); }
}
