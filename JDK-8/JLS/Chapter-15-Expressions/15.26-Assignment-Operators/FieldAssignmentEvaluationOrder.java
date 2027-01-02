/*
 * @test
 * @summary JLS 15.26.1 (Java SE 8): for a field assignment e.f = rhs the
 *          expression e is evaluated first, then rhs; if e completes abruptly
 *          rhs is not evaluated; if e evaluates to null and the field is not
 *          static, NullPointerException is thrown after rhs has been evaluated;
 *          a static field accessed through a null primary does not throw.
 * @run main FieldAssignmentEvaluationOrder
 */

import java.util.ArrayList;
import java.util.List;

public class FieldAssignmentEvaluationOrder {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static class Holder {
        Object value = "init";
        static Object staticValue = "init";
    }

    static class Marker extends RuntimeException { }
    static class EvalException extends RuntimeException { }

    static final List<String> order = new ArrayList<>();
    static final Holder REAL = new Holder();

    static Holder getHolder(String tag) {
        order.add(tag);
        return null;
    }

    static Holder getRealHolder() {
        order.add("e");
        return REAL;
    }

    static Holder throwingHolder() {
        order.add("e");
        throw new EvalException();
    }

    static Object evalRhs(String tag) {
        order.add(tag);
        return "rhs";
    }

    static Object throwingRhs() {
        order.add("rhs");
        throw new Marker();
    }

    public static void main(String[] args) {
        // e evaluated, rhs evaluated and throws -> rhs exception wins over NPE
        order.clear();
        boolean gotMarker = false;
        try {
            getHolder("e").value = throwingRhs();
        } catch (Marker m) {
            gotMarker = true;
        } catch (NullPointerException e) {
            // wrong order
        }
        check(gotMarker, "rhs exception thrown before the null check");
        check(order.toString().equals("[e, rhs]"), "e evaluated before rhs");

        // abrupt e -> rhs not evaluated
        order.clear();
        boolean gotEval = false;
        try {
            throwingHolder().value = evalRhs("rhs");
        } catch (EvalException e) {
            gotEval = true;
        }
        check(gotEval, "abrupt e completes assignment abruptly");
        check(order.toString().equals("[e]"), "rhs not evaluated when e throws");

        // e null and rhs completes normally -> NPE after rhs evaluation
        order.clear();
        boolean gotNpe = false;
        try {
            getHolder("e").value = evalRhs("rhs");
        } catch (NullPointerException e) {
            gotNpe = true;
        }
        check(gotNpe, "null e throws NullPointerException");
        check(order.toString().equals("[e, rhs]"), "rhs evaluated before NullPointerException");

        // normal assignment: e, then rhs, then store
        order.clear();
        getRealHolder().value = evalRhs("rhs");
        check("rhs".equals(REAL.value), "rhs assigned to field");
        check(order.toString().equals("[e, rhs]"), "e then rhs then store");

        // static field: null primary is allowed, no null check
        Holder nil = null;
        nil.staticValue = "assigned";
        check("assigned".equals(Holder.staticValue),
              "static field assignment through null primary does not throw");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
