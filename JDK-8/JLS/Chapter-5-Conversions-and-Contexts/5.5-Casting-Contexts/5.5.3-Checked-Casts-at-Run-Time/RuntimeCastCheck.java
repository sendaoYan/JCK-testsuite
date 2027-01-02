/*
 * @test
 * @summary JLS 5.5.3 (Java SE 8): run-time check algorithm. Ordinary class R:
 *          T class requires R to be T or a subclass; T interface requires R to
 *          implement T; T array always throws. Array R: T class must be Object;
 *          T interface must be Serializable or Cloneable; T array TC[] requires
 *          the same primitive component type or a recursive component check.
 *          A null value is allowed by every checked cast.
 * @run main RuntimeCastCheck
 */

import java.io.Serializable;

interface Colorable { void setColor(int c); }
class Point { int x, y; }
class ColoredPoint extends Point implements Colorable { public void setColor(int c) {} }

public class RuntimeCastCheck {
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
        // R ordinary class, T interface: R must implement T.
        expectCCE(new Action() { public void run() { Object o = new Point(); Colorable c = (Colorable) o; } },
                  "Point is not Colorable");
        Object cp = new ColoredPoint();
        Colorable ok = (Colorable) cp;
        check(ok == cp, "ColoredPoint implements Colorable");

        // R ordinary class, T class: R must be T or a subclass.
        Object str = "x";
        String s = (String) str;
        check(s.equals("x"), "String -> String");
        expectCCE(new Action() { public void run() { Object o = new Integer(1); String x = (String) o; } },
                  "Integer is not a String");

        // R ordinary class, T array: always throws.
        expectCCE(new Action() { public void run() { Object o = new Point(); int[] a = (int[]) o; } },
                  "Point -> int[]");

        // R array, T class: T must be Object.
        Object oarr = new int[1];
        Object o2 = (Object) oarr;
        check(o2 == oarr, "array -> Object");
        expectCCE(new Action() { public void run() { Object o = new int[1]; Number n = (Number) o; } },
                  "int[] -> Number");

        // R array, T interface: only Serializable or Cloneable.
        expectCCE(new Action() { public void run() { Object o = new int[1]; Colorable c = (Colorable) o; } },
                  "int[] -> Colorable");
        expectCCE(new Action() { public void run() { Object o = new String[1]; CharSequence c = (CharSequence) o; } },
                  "String[] -> CharSequence");
        Serializable ser = (Serializable) (Object) new int[1];
        check(ser instanceof int[], "int[] -> Serializable");
        Cloneable cl = (Cloneable) (Object) new String[1];
        check(cl instanceof String[], "String[] -> Cloneable");

        // R array, T array: component primitive types must be the same.
        expectCCE(new Action() { public void run() { Object o = new int[1]; long[] a = (long[]) o; } },
                  "int[] -> long[]");

        // R array, T array: recursive component check.
        Object os = new String[1];
        String[] sa = (String[]) os;
        check(sa.length == 1, "String[] -> String[]");
        expectCCE(new Action() { public void run() { Object o = new Object[1]; String[] a = (String[]) o; } },
                  "Object[] -> String[]");
        expectCCE(new Action() { public void run() { Object o = new Point[1]; Colorable[] a = (Colorable[]) o; } },
                  "Point[] -> Colorable[]");
        Object ocp = new ColoredPoint[1];
        Colorable[] ca = (Colorable[]) ocp;
        check(ca.length == 1, "ColoredPoint[] -> Colorable[]");

        // A null value is allowed by every checked cast.
        Object nul = null;
        Colorable nc = (Colorable) nul;
        long[] na = (long[]) nul;
        check(nc == null && na == null, "null casts succeed");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
