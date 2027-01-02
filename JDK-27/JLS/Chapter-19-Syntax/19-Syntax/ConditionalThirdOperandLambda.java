/*
 * @test
 * @summary JLS 19 (ConditionalExpression): the third operand of a conditional
 *          expression may be a lambda expression; when the second operand is
 *          cast to the same functional interface (or both operands are lambdas
 *          under a functional interface target), the conditional expression is
 *          compatible with that target type.
 * @run main ConditionalThirdOperandLambda
 */

import java.util.function.Supplier;

public class ConditionalThirdOperandLambda {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static Object selectObject(boolean b) {
        return b ? "a" : (Supplier<String>) () -> "b";
    }

    static Runnable selectRunnable(boolean b, int[] count) {
        return b ? (Runnable) () -> count[0]++ : () -> count[0] += 2;
    }

    static Supplier<String> selectSupplier(boolean b) {
        return b ? () -> "p" : () -> "q";
    }

    public static void main(String[] args) {
        check("a".equals(selectObject(true)), "second operand selected");
        Object o = selectObject(false);
        check(o instanceof Supplier && "b".equals(((Supplier<?>) o).get()),
              "lambda third operand selected and typed Supplier<String>");
        int[] count = {0};
        selectRunnable(true, count).run();
        check(count[0] == 1, "Runnable second operand runs");
        selectRunnable(false, count).run();
        check(count[0] == 3, "lambda third operand runs");
        check("p".equals(selectSupplier(true).get()), "Supplier second operand");
        check("q".equals(selectSupplier(false).get()), "Supplier lambda third operand");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
