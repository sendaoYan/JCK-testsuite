/*
 * @test
 * @summary JLS 6.3.1.1: it is a compile-time error if a pattern variable is
 *          both introduced by the left operand of && when false and introduced
 *          by the right operand of && when false.
 * @compile/fail/ref=ConditionalAndFalseDuplicate.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalAndFalseDuplicate.java
 */

class ConditionalAndFalseDuplicate {
    void m(Object a, Object b) {
        boolean r = (!(a instanceof String s)) && (!(b instanceof String s));   // error
    }
}
