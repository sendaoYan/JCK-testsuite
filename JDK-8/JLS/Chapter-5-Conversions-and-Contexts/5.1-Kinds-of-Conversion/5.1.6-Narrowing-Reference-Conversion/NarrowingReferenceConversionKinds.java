/*
 * @test
 * @summary JLS 5.1.6 (Java SE 8): the narrowing reference conversions that
 *          require a run-time test: class C to non-parameterized interface K
 *          (C not final, not implementing K); interface J to non-subinterface
 *          K; Cloneable/Serializable to an array type; interface J to
 *          non-final class C; array SC[] to array TC[]. A failed test throws
 *          ClassCastException.
 * @run main NarrowingReferenceConversionKinds
 */

import java.io.Serializable;

interface JA {}
interface KB {}
class JAOnly implements JA {}
class Both implements JA, KB {}

interface Colorable { void setColor(int c); }
class Point { int x, y; }
class ColoredPoint extends Point implements Colorable { public void setColor(int c) {} }

public class NarrowingReferenceConversionKinds {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    interface Action { void run(); }

    static void expectCCE(Action a, String msg) {
        try {
            a.run();
        } catch (ClassCastException expected) {
            passed++;
            return;
        }
        throw new AssertionError(msg + ": expected ClassCastException");
    }

    public static void main(String[] args) {
        // class C -> non-parameterized interface K
        expectCCE(new Action() { public void run() { Colorable c = (Colorable) new Point(); } },
                  "Point -> Colorable");
        Point p = new ColoredPoint();
        Colorable c = (Colorable) p;
        check(c == p, "Point reference holding ColoredPoint -> Colorable");

        // interface J -> interface K (J not a subinterface of K)
        expectCCE(new Action() { public void run() { JA j = new JAOnly(); KB k = (KB) j; } },
                  "JAOnly -> KB");
        JA both = new Both();
        KB k = (KB) both;
        check(k == both, "Both -> KB");

        // Cloneable / Serializable -> array type
        Cloneable cl = new int[1];
        int[] a = (int[]) cl;
        check(a.length == 1, "Cloneable -> int[]");
        Serializable ser = new String[1];
        String[] sa = (String[]) ser;
        check(sa.length == 1, "Serializable -> String[]");
        expectCCE(new Action() { public void run() {
            Cloneable notArray = new java.util.ArrayList<Object>();
            int[] x = (int[]) notArray;
        } }, "ArrayList (Cloneable) -> int[]");

        // interface J -> non-final class C
        JA j = new Both();
        Both b = (Both) j;
        check(b == j, "interface -> non-final class succeeds");

        // array SC[] -> array TC[] where SC -> TC is a narrowing reference conversion
        Object[] oa = new String[1];
        String[] strArr = (String[]) oa;
        check(strArr.length == 1, "Object[] -> String[]");
        expectCCE(new Action() { public void run() { Object[] oa2 = new Object[1]; String[] x = (String[]) oa2; } },
                  "Object[] holding Object[] -> String[]");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
