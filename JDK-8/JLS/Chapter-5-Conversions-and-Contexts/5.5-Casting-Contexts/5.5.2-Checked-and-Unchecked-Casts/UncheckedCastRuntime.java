/*
 * @test
 * @summary JLS 5.5.2 (Java SE 8): a statically correct cast performs no
 *          run-time action; a completely unchecked cast also performs no
 *          run-time action; a partially unchecked cast performs a run-time
 *          check between the erasures |S| and |T|; a checked cast performs a
 *          run-time check; casts to a type variable are unchecked and erase.
 * @run main UncheckedCastRuntime
 */

import java.util.ArrayList;
import java.util.List;

public class UncheckedCastRuntime {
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

    @SuppressWarnings("unchecked")
    static <T> T uncheckedTypeVarCast(Object o) {
        return (T) o;
    }

    @SuppressWarnings("unchecked")
    public static void main(String[] args) {
        // Partially unchecked cast Object -> List<String>: the run-time check
        // is performed as |S| -> |T|, i.e. Object -> List, which succeeds for an
        // ArrayList<Integer>; the element read then fails.
        Object o = new ArrayList<Integer>();
        ((List<Integer>) o).add(1);
        List<String> ls = (List<String>) o;
        check(ls.size() == 1, "partially unchecked cast checks only the erasure");
        final List<String> polluted = ls;
        expectCCE(new Action() { public void run() { String s = polluted.get(0); } },
                  "element read from polluted List<String>");

        // Partially unchecked cast whose erased types are incompatible:
        // the Object -> List run-time check fails immediately.
        expectCCE(new Action() { public void run() { List<String> bad = (List<String>) new Object(); } },
                  "(List<String>) new Object()");

        // Completely unchecked cast: raw List -> List<String>. |List| <: |List|,
        // so no run-time action is performed even though the list holds an Integer.
        List raw = new ArrayList<Integer>();
        raw.add(2);
        List<String> cs = (List<String>) raw;
        check(cs.size() == 1, "completely unchecked cast performs no run-time action");
        final List<String> polluted2 = cs;
        expectCCE(new Action() { public void run() { String s = polluted2.get(0); } },
                  "element read after completely unchecked cast");

        // Cast to a type variable is unchecked; erasure to Object means the
        // cast itself performs no run-time check.
        Object tv = UncheckedCastRuntime.<Object>uncheckedTypeVarCast(o);
        check(tv == o, "cast to type variable erases to Object and performs no check");

        // Statically known correct cast (S <: T): no run-time action.
        List<String> ok = (List<String>) new ArrayList<String>();
        check(ok.isEmpty(), "statically correct cast");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
