/*
 * @test
 * @summary JLS 5.1.6.3: run-time validity check for narrowing reference
 *          conversions. An array object may be converted to a class only if the
 *          class is Object, and to an interface only if it is Serializable or
 *          Cloneable; interface-typed array components are checked recursively.
 *          A partially unchecked cast from Collection<?> to ArrayList<String>
 *          still performs the run-time check.
 * @run main ArrayAndInterfaceRunTimeChecks
 */

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;

interface Colorable { void setColor(int color); }

public class ArrayAndInterfaceRunTimeChecks {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static void expectCCE(Runnable r, String msg) {
        try {
            r.run();
            throw new AssertionError("expected ClassCastException: " + msg);
        } catch (ClassCastException expected) {
            passed++;
        }
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        // Example 5.5-3: int[] -> Colorable and int[] -> String throw CCE.
        Object o = new int[0];
        expectCCE(() -> { Colorable c = (Colorable) o; }, "int[] to Colorable");
        expectCCE(() -> { String s = (String) o; }, "int[] to String");

        // Array of an interface type: casts to Object, the same array type, and
        // Cloneable succeed; casts to Serializable[] and String[] fail.
        Object oa = new CharSequence[1];
        Object asObject = (Object) oa;
        CharSequence[] cs = (CharSequence[]) oa;
        Cloneable cl = (Cloneable) oa;
        check(asObject == oa && cs == oa && cl == oa, "array of interface type valid casts");
        expectCCE(() -> { Serializable[] ser = (Serializable[]) oa; }, "CharSequence[] to Serializable[]");
        expectCCE(() -> { String[] ss = (String[]) oa; }, "CharSequence[] to String[]");

        // Partially unchecked conversion from Collection<?> to ArrayList<String>
        // performs a run-time check of the erased types.
        Collection<?> c = new HashSet<String>();
        expectCCE(() -> { ArrayList<String> al = (ArrayList<String>) c; }, "HashSet to ArrayList<String>");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
