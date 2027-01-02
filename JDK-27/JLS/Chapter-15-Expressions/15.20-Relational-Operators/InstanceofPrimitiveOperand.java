/*
 * @test
 * @summary JLS 15.20.2: the RelationalExpression of instanceof must be of a
 *          reference type or the null type, or a compile-time error occurs.
 *          In JDK 27 the compiler gates a primitive operand behind the
 *          preview primitive-patterns feature, so without --enable-preview
 *          the program is rejected.
 * @compile/fail/ref=InstanceofPrimitiveOperand.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US InstanceofPrimitiveOperand.java
 */

class InstanceofPrimitiveOperand {
    boolean m() { return 1 instanceof Integer; }
}
