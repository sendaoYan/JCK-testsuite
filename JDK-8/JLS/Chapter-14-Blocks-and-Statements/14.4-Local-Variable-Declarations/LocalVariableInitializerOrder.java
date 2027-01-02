/*
 * @test
 * @summary JLS 14.4 / 14.4.2 (Java SE 8): declarators of a local variable
 *          declaration are executed left to right; if evaluation of an
 *          initializer completes abruptly, later declarators are not evaluated
 *          and the declaration completes abruptly; the declaration completes
 *          normally only if the last initializer completes normally.
 * @run main LocalVariableInitializerOrder
 */

import java.util.ArrayList;
import java.util.List;

public class LocalVariableInitializerOrder {
    static int passed;
    static void check(boolean cond, String msg) { if (!cond) throw new AssertionError(msg); passed++; }

    static int gCalls;
    static final List<String> order = new ArrayList<>();

    static boolean f() {
        order.add("f");
        throw new RuntimeException("f failed");
    }

    static int g() {
        gCalls++;
        order.add("g");
        return 1;
    }

    static int first() {
        order.add("first");
        return 10;
    }

    static int second() {
        order.add("second");
        return 20;
    }

    static int thrower() {
        order.add("thrower");
        throw new RuntimeException("thrower failed");
    }

    public static void main(String[] args) {
        // The first initializer completes abruptly: the second declarator is
        // not evaluated.
        gCalls = 0;
        order.clear();
        boolean caught = false;
        try {
            int a = (f() ? 1 : 0), b = g();
        } catch (RuntimeException e) {
            caught = "f failed".equals(e.getMessage());
        }
        check(caught, "abrupt first initializer propagates");
        check(gCalls == 0 && order.toString().equals("[f]"),
                "later declarator not evaluated after abrupt first initializer: " + order);

        // Declarators are evaluated left to right.
        order.clear();
        int x = first(), y = second();
        check(x == 10 && y == 20, "declarator values");
        check(order.toString().equals("[first, second]"), "left-to-right evaluation order: " + order);

        // Last initializer abrupt: declaration completes abruptly, later
        // statements in the same block are not executed.
        order.clear();
        boolean afterDeclaration = false;
        caught = false;
        try {
            int p = first(), q = thrower();
            afterDeclaration = true;
        } catch (RuntimeException e) {
            caught = "thrower failed".equals(e.getMessage());
        }
        check(caught, "abrupt last initializer propagates");
        check(!afterDeclaration, "declaration completes abruptly when last initializer throws");
        check(order.toString().equals("[first, thrower]"),
                "first initializer ran before abrupt last initializer: " + order);

        System.out.println("PASS (" + passed + " assertions)");
    }
}
