/*
 * @test
 * @summary JLS 8.4.1 (Java SE 8): in an inner class's constructor, the type of
 *          the receiver parameter must be the class or interface which is the
 *          immediately enclosing type declaration of the inner class.
 * @compile/fail/ref=ReceiverParameterInnerConstructorWrongType.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ReceiverParameterInnerConstructorWrongType.java
 */
class Outer {
    class Inner {
        Inner(Inner Outer.this) { }   // error: receiver type must be Outer
    }
}
