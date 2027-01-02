/*
 * @test
 * @summary JLS 14.17 (Java SE 8): return with no Expression is allowed in void
 *          methods, constructors and void lambdas; return with an Expression is
 *          allowed in value-returning methods and lambdas; the expression is
 *          evaluated and enclosing finally clauses run before control returns.
 * @run main ReturnSemantics
 */

import java.util.function.IntSupplier;
import java.util.function.Supplier;

public class ReturnSemantics {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static boolean finallyRan;

    ReturnSemantics() {
        return;   // allowed in a constructor
    }

    static void voidMethod(boolean early) {
        if (early) {
            return;
        }
        throw new AssertionError("should not reach here");
    }

    static int valueMethod(boolean positive) {
        if (positive) {
            return 42;
        }
        return -1;
    }

    static int withFinally() {
        try {
            return 7;
        } finally {
            finallyRan = true;
        }
    }

    static int abruptExpression() {
        throw new RuntimeException("evaluation failed");
    }

    static int propagate() {
        return abruptExpression();
    }

    public static void main(String[] args) {
        new ReturnSemantics();
        voidMethod(true);

        // return with no Expression in a void lambda.
        Runnable r = () -> { return; };
        r.run();

        // return with an Expression in value-returning lambdas.
        Supplier<String> s = () -> { return "lambda"; };
        check("lambda".equals(s.get()), "return value in value lambda");
        IntSupplier is = () -> 5;
        check(is.getAsInt() == 5, "expression lambda returns value");

        check(valueMethod(true) == 42, "return positive");
        check(valueMethod(false) == -1, "return negative");

        finallyRan = false;
        check(withFinally() == 7 && finallyRan, "finally runs before return completes");

        boolean caught = false;
        try {
            propagate();
        } catch (RuntimeException e) {
            caught = "evaluation failed".equals(e.getMessage());
        }
        check(caught, "abrupt evaluation of return Expression propagates");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
