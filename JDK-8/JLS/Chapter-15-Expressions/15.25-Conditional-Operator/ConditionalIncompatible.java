/*
 * @test
 * @summary JLS 15.25 (Java SE 8): "It is a compile-time error if either the
 *          second or the third operand expression is an invocation of a void
 *          method."
 * @compile/fail/ref=ConditionalIncompatible.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalIncompatible.java
 */

class ConditionalIncompatible {
    static void nothing() { }
    void m(boolean b) {
        Object o = b ? nothing() : 1;   // error: bad type in conditional expression (void operand)
    }
}
