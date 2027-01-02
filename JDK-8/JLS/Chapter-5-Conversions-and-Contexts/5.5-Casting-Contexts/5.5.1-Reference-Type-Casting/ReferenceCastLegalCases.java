/*
 * @test
 * @summary JLS 5.5.1/5.5.3 (Java SE 8): legal reference casts: Object to an
 *          array type; array to Serializable/Cloneable; non-final class to
 *          interface; interface to non-final class; intersection type casts
 *          that pass the compile-time rules and are checked at run time.
 * @run main ReferenceCastLegalCases
 */

interface Colorable { void setColor(int c); }
class Point { int x, y; }
class ColoredPoint extends Point implements Colorable { public void setColor(int c) {} }

public class ReferenceCastLegalCases {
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
        // class Object -> array type
        Object o = new int[1];
        int[] ia = (int[]) o;
        check(ia.length == 1, "Object -> array");

        // array -> Serializable / Cloneable
        java.io.Serializable ser = (java.io.Serializable) new String[1];
        check(ser instanceof String[], "array -> Serializable");
        Cloneable cl = (Cloneable) new int[1];
        check(cl instanceof int[], "array -> Cloneable");

        // non-final class -> interface: compile-time legal, checked at run time
        expectCCE(new Action() { public void run() { Colorable c = (Colorable) new Point(); } },
                  "Point does not implement Colorable");
        Point p = new ColoredPoint();
        Colorable c = (Colorable) p;
        check(c == p, "non-final class -> interface succeeds for an implementing object");

        // interface -> non-final class
        CharSequence cs = new StringBuilder("s");
        StringBuilder sb = (StringBuilder) cs;
        check(sb.toString().equals("s"), "interface -> non-final class");

        // Cast to an intersection type: legal if every component is legal,
        // and each component is checked at run time.
        Object str = "x";
        expectCCE(new Action() { public void run() { Object x = (Runnable & java.io.Serializable) str; } },
                  "String -> Runnable & Serializable");
        Object lambda = (Runnable & java.io.Serializable) (() -> { });
        check(lambda instanceof Runnable && lambda instanceof java.io.Serializable,
              "lambda -> Runnable & Serializable");

        // Cast from CharSequence to String & Runnable is legal at compile time
        // (String is final and implements CharSequence; interface to interface
        // is always legal) but always fails at run time.
        CharSequence cs2 = "y";
        expectCCE(new Action() { public void run() { Object x = (String & Runnable) cs2; } },
                  "CharSequence -> String & Runnable");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
