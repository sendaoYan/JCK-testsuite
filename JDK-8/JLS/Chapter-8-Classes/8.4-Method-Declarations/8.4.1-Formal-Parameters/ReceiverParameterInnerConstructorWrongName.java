/*
 * @test
 * @summary JLS 8.4.1 (Java SE 8): in an inner class's constructor, the name of
 *          the receiver parameter must be Identifier.this where Identifier is
 *          the simple name of the immediately enclosing type declaration.
 * @compile/fail/ref=ReceiverParameterInnerConstructorWrongName.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReceiverParameterInnerConstructorWrongName.java
 */
class Outer {
    class Inner {
        Inner(Outer Inner.this) { }   // error: receiver name must be Outer.this
    }
}
