/*
 * @test
 * @summary JLS 6.3.1.2: it is a compile-time error if a pattern variable is
 *          both introduced by the left operand of || when false and introduced
 *          by the right operand of || when false.
 * @compile/fail/ref=ConditionalOrFalseDuplicate.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalOrFalseDuplicate.java
 */

class ConditionalOrFalseDuplicate {
    void m(Object a, Object b) {
        boolean r = (!(a instanceof String s)) || (!(b instanceof String s));   // error
    }
}
