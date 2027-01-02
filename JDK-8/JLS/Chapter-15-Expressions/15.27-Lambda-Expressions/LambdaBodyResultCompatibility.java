/*
 * @test
 * @summary JLS 15.27.2 / 15.27.3 (Java SE 8): a statement-expression lambda body
 *          is compatible with both a void-producing and a value-producing
 *          function type (Predicate and Consumer); result expressions appear
 *          in an assignment context and may be boxed; a block that throws is
 *          both void-compatible and value-compatible.
 * @run main LambdaBodyResultCompatibility
 */

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class LambdaBodyResultCompatibility {
    static int passed;

    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        List<String> list = new ArrayList<>();
        // Predicate has a boolean result and Consumer a void result; the same
        // statement expression list.add(s) is compatible with both (15.27.3).
        Predicate<String> p = s -> list.add(s);
        Consumer<String> c = s -> list.add(s);
        check(p.test("x"), "Predicate lambda yields the add() boolean result");
        c.accept("y");
        check(list.size() == 2 && list.get(0).equals("x") && list.get(1).equals("y"),
              "Consumer lambda discards the add() result");

        // Result expressions are in an assignment context: int boxes to Integer.
        Function<String, Integer> len = s -> s.length();
        check(len.apply("abc") == 3, "result expression boxes int to Integer");
        Function<Integer, Integer> inc = x -> x + 1;
        check(inc.apply(41) == 42, "computed int result expression boxes to Integer");

        // A throwing block cannot complete normally and has no return statements,
        // so it is both void-compatible and value-compatible.
        Runnable rt = () -> { throw new RuntimeException("r"); };
        Supplier<String> st = () -> { throw new RuntimeException("s"); };
        boolean rThrew = false;
        try {
            rt.run();
        } catch (RuntimeException e) {
            rThrew = "r".equals(e.getMessage());
        }
        check(rThrew, "throwing block invoked through Runnable");
        boolean sThrew = false;
        try {
            st.get();
        } catch (RuntimeException e) {
            sThrew = "s".equals(e.getMessage());
        }
        check(sThrew, "throwing block invoked through Supplier");

        System.out.println("PASS (" + passed + " assertions)");
    }
}
