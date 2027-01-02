/*
 * @test
 * @summary JLS 6.3.1.4: the six compile-time error conditions for a conditional
 *          expression a ? b : c, each arising when the same pattern variable is
 *          introduced by two operands in a conflicting way (a true/c true,
 *          a true/c false, a false/b true, a false/b false, b true/c true,
 *          b false/c false).
 * @compile/fail/ref=ConditionalOperatorDuplicate.out -XDrawDiagnostics -J-Duser.language=en -J-Duser.country=US ConditionalOperatorDuplicate.java
 */

class ConditionalOperatorDuplicate {
    void cond1(Object a, Object b) {
        boolean r = (a instanceof String s) ? true : (b instanceof String s);
    }

    void cond2(Object a, Object b) {
        boolean r = (a instanceof String s) ? true : !(b instanceof String s);
    }

    void cond3(Object a, Object b) {
        boolean r = !(a instanceof String s) ? (b instanceof String s) : false;
    }

    void cond4(Object a, Object b) {
        boolean r = !(a instanceof String s) ? !(b instanceof String s) : false;
    }

    void cond5(Object a, Object b, boolean c) {
        boolean r = c ? (a instanceof String s) : (b instanceof String s);
    }

    void cond6(Object a, Object b, boolean c) {
        boolean r = c ? !(a instanceof String s) : !(b instanceof String s);
    }
}
