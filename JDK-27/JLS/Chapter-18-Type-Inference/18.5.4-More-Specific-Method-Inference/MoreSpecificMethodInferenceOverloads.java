/*
 * @test
 * @summary JLS 18.5.4: when both methods are applicable and the second is
 *          generic, inference determines whether the first is more specific;
 *          for implicitly typed lambdas the primitive-returning functional
 *          interface is more specific when the result expression is a
 *          standalone primitive expression, and generic collection overloads
 *          select the more specific parameter type.
 * @run main MoreSpecificMethodInferenceOverloads
 */

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class MoreSpecificMethodInferenceOverloads {
    static int passed;
    static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
        passed++;
    }

    static String m(IntSupplier s) { return "IntSupplier"; }
    static <T> String m(Supplier<T> s) { return "Supplier"; }

    static String n(ArrayList<String> l) { return "ArrayList"; }
    static <T> String n(List<T> l) { return "List"; }

    static <T> String p(UnaryOperator<T> f) { return "UnaryOperator"; }
    static <T> String p(Function<T, T> f) { return "Function"; }

    public static void main(String[] args) {
        check("IntSupplier".equals(m(() -> 1)),
              "IntSupplier more specific for standalone primitive result expression");
        check("Supplier".equals(m(() -> "a")),
              "generic Supplier<T> selected for reference result expression");
        check("ArrayList".equals(n(new ArrayList<String>())),
              "ArrayList overload more specific than generic List<T>");
        check("List".equals(n(new LinkedList<String>())),
              "generic List<T> selected when ArrayList not applicable");
        check("UnaryOperator".equals(p((String s) -> s)),
              "UnaryOperator<T> more specific than generic Function<T,T>");
        check("Function".equals(p((Function<String, String>) s -> s)),
              "Function selected when argument is a Function");
        System.out.println("PASS (" + passed + " assertions)");
    }
}
