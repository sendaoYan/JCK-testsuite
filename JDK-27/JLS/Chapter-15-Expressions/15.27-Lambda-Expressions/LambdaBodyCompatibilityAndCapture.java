/*
 * @test
 * @summary JLS 15.27.2: enhanced-for loop variables are treated as distinct
 *          for each iteration and are effectively final, so they may be
 *          captured; a block body that throws or loops forever is both
 *          void-compatible and value-compatible; a statement expression body
 *          is compatible with both a void-producing and a value-producing
 *          function type.
 * @run main LambdaBodyCompatibilityAndCapture
 */

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class LambdaBodyCompatibilityAndCapture {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    public static void main(String[] args) {
        // m9: enhanced-for variable captured per iteration
        String[] arr = { "a", "b", "c" };
        List<Supplier<String>> suppliers = new ArrayList<>();
        for (String s : arr) {
            suppliers.add(() -> s);
        }
        check(suppliers.get(0).get().equals("a")
                && suppliers.get(1).get().equals("b")
                && suppliers.get(2).get().equals("c"),
                "enhanced-for variable is effectively final per iteration");

        // statement expression body works for both Predicate and Consumer
        List<String> list = new ArrayList<>();
        Predicate<String> p = s -> list.add(s);
        Consumer<String> c = s -> list.add(s);
        check(p.test("x"), "Predicate lambda body yields add result");
        c.accept("y");
        check(list.size() == 2 && list.get(0).equals("x") && list.get(1).equals("y"),
                "Consumer lambda discards add result");

        // blocks that cannot complete normally are both void- and value-compatible
        Runnable r1 = () -> { throw new RuntimeException(); };
        Supplier<String> s1 = () -> { throw new RuntimeException(); };
        Runnable r2 = () -> { while (true); };
        Supplier<String> s2 = () -> { while (true); };
        check(r1 != null && s1 != null && r2 != null && s2 != null,
                "throw/while(true) blocks compile for void and value targets");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
